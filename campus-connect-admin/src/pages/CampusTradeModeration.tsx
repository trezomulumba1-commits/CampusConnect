import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { ShoppingBag, CheckCircle, XCircle, ExternalLink, ChevronLeft, Plus, X, Search, Filter, Image as ImageIcon, Tag } from "lucide-react";
import { Link } from "react-router-dom";

export default function CampusTradeModeration() {
  const [items, setItems] = useState<any[]>([]);
  const [isCreating, setIsCreating] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [categoryFilter, setCategoryFilter] = useState("All");
  const [newItem, setNewItem] = useState({
    title: "",
    price: "",
    description: "",
    category: "Electronics",
    condition: "New",
    brand: "",
    model: "",
    contact_phone: "",
    contact_whatsapp: "",
    faults_description: "",
    image_url: "",
    is_approved: true
  });
  const [uploading, setUploading] = useState(false);
  const [uploadProgress, setUploadProgress] = useState("");
  const [selectedFiles, setSelectedFiles] = useState<File[]>([]);
  const [activeImages, setActiveImages] = useState<Record<string, string>>({});

  // LIGHTWEIGHT RESIZE (FAST)
  const resizeImage = async (file: File): Promise<Blob> => {
    return new Promise((resolve) => {
      const img = new Image();
      img.src = URL.createObjectURL(file);
      img.onload = () => {
        const canvas = document.createElement("canvas");
        const MAX_WIDTH = 1200;
        const scale = MAX_WIDTH / img.width;
        const width = img.width > MAX_WIDTH ? MAX_WIDTH : img.width;
        const height = img.width > MAX_WIDTH ? img.height * scale : img.height;
        
        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext("2d");
        ctx?.drawImage(img, 0, 0, width, height);
        canvas.toBlob((blob) => {
          URL.revokeObjectURL(img.src);
          resolve(blob || file);
        }, "image/jpeg", 0.75);
      };
    });
  };

  const uploadToStorage = async (file: File, index: number, total: number): Promise<string | null> => {
    const resizedBlob = await resizeImage(file);
    const fileName = `${Date.now()}_${Math.random().toString(36).slice(2)}.jpg`;
    const filePath = `listings/${fileName}`;

    const { error: uploadError } = await supabase.storage
      .from('campustrade')
      .upload(filePath, resizedBlob, { contentType: 'image/jpeg' });

    if (uploadError) throw new Error("Image Upload Failed: " + uploadError.message);

    const { data } = supabase.storage.from('campustrade').getPublicUrl(filePath);
    return data.publicUrl;
  };

  useEffect(() => {
    fetchItems();
  }, []);

  async function fetchItems() {
    const { data, error } = await supabase
      .from('campustrade_items')
      .select('*, campustrade_images(*)')
      .order('created_at', { ascending: false });
    if (error) {
      console.error('Fetch error:', error);
      return;
    }
    if (data) setItems(data);
  }

  const approveItem = async (id: string) => {
    await supabase.from('campustrade_items').update({ is_approved: true }).eq('id', id);
    setItems(items.map(p => p.id === id ? { ...p, is_approved: true } : p));
  };

  const deleteItem = async (id: string) => {
    await supabase.from('campustrade_items').delete().eq('id', id);
    setItems(items.filter(p => p.id !== id));
  };

  // Removed redundant handleUpload

  const handleCreate = async () => {
    if (!newItem.title || !newItem.price) {
      alert("Please enter title and price");
      return;
    }

    try {
      setUploading(true);
      setUploadProgress("Preparing images...");

      // 1. Parallel Upload (FAST PATH)
      const uploadPromises = selectedFiles.map((file, i) => {
        setUploadProgress(`Uploading image ${i + 1}/${selectedFiles.length}...`);
        return uploadToStorage(file, i, selectedFiles.length);
      });

      const uploadedUrls = (await Promise.all(uploadPromises)).filter(Boolean) as string[];
      const mainImage = uploadedUrls[0] || "";

      // 2. Auth Check
      const { data: { user } } = await supabase.auth.getUser();
      if (!user) throw new Error("Auth session expired");

      setUploadProgress("Saving listing...");

      // 3. Create Item
      const { data: insertedData, error } = await supabase.from('campustrade_items').insert([{
        title: newItem.title,
        description: newItem.description,
        category: newItem.category,
        condition: newItem.condition,
        image_url: mainImage,
        price: parseFloat(newItem.price) || 0,
        is_approved: true,
        user_id: user.id,
        brand: newItem.brand || null,
        model: newItem.model || null,
        contact_phone: newItem.contact_phone || null,
        contact_whatsapp: newItem.contact_whatsapp || null,
        faults_description: newItem.condition === "Faulty" ? newItem.faults_description : null
      }]).select();

      if (error) throw error;
      const insertedItem = insertedData?.[0];

      // 4. Link sub-images (Parallel if multiple)
      if (insertedItem && uploadedUrls.length > 0) {
        const imgObjects = uploadedUrls.map((url, index) => ({
          item_id: insertedItem.id,
          image_url: url,
          display_order: index
        }));
        await supabase.from('campustrade_images').insert(imgObjects);
      }

      setIsCreating(false);
      setNewItem({
        title: "",
        price: "",
        description: "",
        category: "Electronics",
        condition: "New",
        brand: "",
        model: "",
        contact_phone: "",
        contact_whatsapp: "",
        faults_description: "",
        image_url: "",
        is_approved: true
      });
      setSelectedFiles([]);
      fetchItems();
    } catch (err: any) {
      alert('Error: ' + err.message);
    } finally {
      setUploading(false);
      setUploadProgress("");
    }
  };

  const filteredItems = items.filter(item => {
    const matchesSearch = item.title?.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          item.description?.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesCategory = categoryFilter === "All" || item.category === categoryFilter;
    return matchesSearch && matchesCategory;
  });

  const categories = ["All", "Electronics", "Books", "Clothing", "Furniture", "Other"];

  return (
    <div className="space-y-6">

      {/* --- CREATE MODAL --- */}
      {isCreating && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm z-[100] flex items-center justify-center p-6">
          <div className="card bg-surface-elevated max-w-lg w-full p-0 overflow-hidden">
            <div className="flex items-center justify-between p-5 border-b border-border">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 bg-sage-green/10 rounded-lg flex items-center justify-center text-sage-green">
                  <Plus size={20} />
                </div>
                <div>
                  <h2 className="font-semibold">New CampusTrade Listing</h2>
                  <p className="text-xs text-text-muted">Create a campustrade item</p>
                </div>
              </div>
              <button onClick={() => setIsCreating(false)} className="p-2 rounded-lg hover:bg-surface-hover transition-colors">
                <X size={18} className="text-text-muted" />
              </button>
            </div>
            <div className="p-5 space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Item Name</label>
                  <input className="input-field" placeholder="Product name" value={newItem.title} onChange={e => setNewItem({...newItem, title: e.target.value})} />
                </div>
                <div>
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Price (K)</label>
                  <input className="input-field" placeholder="0.00" value={newItem.price} onChange={e => setNewItem({...newItem, price: e.target.value})} />
                </div>
                <div>
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Category</label>
                  <select className="input-field appearance-none cursor-pointer" value={newItem.category} onChange={e => setNewItem({...newItem, category: e.target.value})}>
                    <option>Electronics</option>
                    <option>Books</option>
                    <option>Clothing</option>
                    <option>Furniture</option>
                    <option>Other</option>
                  </select>
                </div>
                
                {/* Brand & Model */}
                <div>
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Brand</label>
                  <input className="input-field" placeholder="e.g. Apple" value={newItem.brand} onChange={e => setNewItem({...newItem, brand: e.target.value})} />
                </div>
                <div>
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Model</label>
                  <input className="input-field" placeholder="e.g. iPhone 13 Pro" value={newItem.model} onChange={e => setNewItem({...newItem, model: e.target.value})} />
                </div>

                {/* Condition & Contacts */}
                <div>
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Condition</label>
                  <select className="input-field appearance-none cursor-pointer" value={newItem.condition} onChange={e => setNewItem({...newItem, condition: e.target.value})}>
                    <option>New</option>
                    <option>Like New</option>
                    <option>Gently Used</option>
                    <option>Faulty</option>
                  </select>
                </div>
                <div>
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">WhatsApp Number</label>
                  <input className="input-field" placeholder="e.g. 26097..." value={newItem.contact_whatsapp} onChange={e => setNewItem({...newItem, contact_whatsapp: e.target.value})} />
                </div>

                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Phone Number</label>
                  <input className="input-field" placeholder="e.g. +26097..." value={newItem.contact_phone} onChange={e => setNewItem({...newItem, contact_phone: e.target.value})} />
                </div>

                {/* Faults Description (Conditional) */}
                {newItem.condition === "Faulty" && (
                  <div className="col-span-2">
                    <label className="text-xs font-medium text-red-500 mb-1.5 block">Describe the Faults</label>
                    <textarea className="input-field h-16 resize-none border-red-500/30 focus:border-red-500" placeholder="What is wrong with the item?" value={newItem.faults_description} onChange={e => setNewItem({...newItem, faults_description: e.target.value})} />
                  </div>
                )}

                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Description</label>
                  <textarea className="input-field h-20 resize-none" placeholder="Item description..." value={newItem.description} onChange={e => setNewItem({...newItem, description: e.target.value})} />
                </div>
                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Product Images (Max 5)</label>
                  <div className="flex flex-wrap gap-2 mb-3">
                    {selectedFiles.map((file, i) => (
                      <div key={i} className="relative w-16 h-16 rounded-lg overflow-hidden bg-surface">
                        <img src={URL.createObjectURL(file)} className="w-full h-full object-cover" />
                        <button onClick={() => setSelectedFiles(selectedFiles.filter((_, idx) => idx !== i))} className="absolute top-1 right-1 p-0.5 bg-black/50 rounded-full text-white">
                          <X size={10} />
                        </button>
                      </div>
                    ))}
                    {selectedFiles.length < 5 && (
                      <label className="w-16 h-16 rounded-lg border-2 border-dashed border-border flex items-center justify-center cursor-pointer hover:border-sage-green transition-colors">
                        <input type="file" multiple accept="image/*" className="hidden" onChange={e => setSelectedFiles([...selectedFiles, ...Array.from(e.target.files || [])].slice(0, 5))} />
                        <Plus size={16} className="text-text-muted" />
                      </label>
                    )}
                  </div>
                  {uploading && (
                    <div className="flex items-center gap-2 mt-2">
                      <div className="w-4 h-4 border-2 border-sage-green border-t-transparent rounded-full animate-spin"></div>
                      <p className="text-[10px] text-sage-green font-medium italic">{uploadProgress}</p>
                    </div>
                  )}
                </div>
              </div>
            </div>
            <div className="p-5 border-t border-border flex gap-3 justify-end">
              <button onClick={() => setIsCreating(false)} className="btn-ghost text-sm">Cancel</button>
              <button onClick={handleCreate} className="btn-primary text-sm flex items-center gap-2">
                <Plus size={14} /> Create Listing
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <Link to="/" className="text-xs text-text-muted hover:text-sage-green transition-colors flex items-center gap-1">
              <ChevronLeft size={12} /> Dashboard
            </Link>
          </div>
          <h1 className="text-2xl font-bold tracking-tight">CampusTrade</h1>
          <p className="text-sm text-text-muted mt-1">Manage and moderate campus trade listings</p>
        </div>
        <button onClick={() => setIsCreating(true)} className="btn-primary text-sm flex items-center gap-2">
          <Plus size={16} /> New Listing
        </button>
      </div>

      {/* Search & Filter */}
      <div className="flex flex-col md:flex-row gap-3">
        <div className="flex-1 relative">
          <Search size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
          <input 
            type="text" 
            placeholder="Search products..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-field pl-10"
          />
        </div>
        <div className="relative">
          <Filter size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted pointer-events-none" />
          <select 
            value={categoryFilter}
            onChange={(e) => setCategoryFilter(e.target.value)}
            className="input-field pl-10 pr-8 min-w-[160px] appearance-none cursor-pointer"
          >
            {categories.map(c => <option key={c} value={c}>{c}</option>)}
          </select>
        </div>
      </div>

      {/* Items Grid */}
      {filteredItems.length === 0 ? (
        <div className="card p-12 text-center">
          <ShoppingBag size={40} className="mx-auto text-text-muted/20 mb-4" />
          <p className="text-sm text-text-muted">No listings found</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {filteredItems.map((item) => {
            const currentImg = activeImages[item.id] || item.image_url;
            return (
              <div key={item.id} className="card p-0 overflow-hidden flex flex-col border border-border/60 hover:border-border transition-colors">
                {/* Image */}
                <div className="h-44 bg-surface flex items-center justify-center relative">
                  {currentImg ? (
                    <img src={currentImg} alt={item.title} className="w-full h-full object-cover" />
                  ) : (
                    <ImageIcon size={28} className="text-text-muted/20" />
                  )}
                  <div className="absolute top-3 right-3">
                    <span className={`badge text-[10px] ${item.is_approved ? 'badge-success' : 'badge-warning'}`}>
                      {item.is_approved ? 'Live' : 'Pending'}
                    </span>
                  </div>
                  <div className="absolute top-3 left-3">
                    <span className="badge bg-black/60 text-white border-white/10 text-[10px]">
                      <Tag size={8} /> {item.category}
                    </span>
                  </div>
                </div>

                {/* Sub-Images Carousel Strip */}
                {item.campustrade_images && item.campustrade_images.length > 0 && (
                  <div className="flex gap-1.5 p-2 bg-[#09090B] overflow-x-auto border-b border-border">
                    {item.campustrade_images.map((img: any, idx: number) => (
                      <button
                        key={img.id || idx}
                        onClick={() => setActiveImages({ ...activeImages, [item.id]: img.image_url })}
                        className={`w-10 h-10 rounded overflow-hidden border flex-shrink-0 transition-all ${
                          (activeImages[item.id] || item.image_url) === img.image_url
                            ? "border-sage-green scale-95"
                            : "border-transparent opacity-60 hover:opacity-100"
                        }`}
                      >
                        <img src={img.image_url} className="w-full h-full object-cover" />
                      </button>
                    ))}
                  </div>
                )}
                
                {/* Content */}
                <div className="p-4 flex-1 flex flex-col">
                  <div className="flex justify-between items-start mb-2">
                    <h3 className="font-semibold text-sm leading-tight">{item.title}</h3>
                    <span className="text-sage-green font-bold text-sm whitespace-nowrap ml-2">K{item.price}</span>
                  </div>

                  {/* Brand & Model tags */}
                  {(item.brand || item.model) && (
                    <div className="flex flex-wrap gap-1.5 mb-2">
                      {item.brand && (
                        <span className="text-[10px] bg-surface-hover border border-border px-1.5 py-0.5 rounded text-text-secondary font-medium">
                          Brand: {item.brand}
                        </span>
                      )}
                      {item.model && (
                        <span className="text-[10px] bg-surface-hover border border-border px-1.5 py-0.5 rounded text-text-secondary font-medium">
                          Model: {item.model}
                        </span>
                      )}
                    </div>
                  )}

                  {/* Condition Badge */}
                  <div className="mb-2">
                    <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${
                      item.condition === 'New' ? 'text-emerald-400 bg-emerald-950/10 border-emerald-500/25' :
                      item.condition === 'Like New' ? 'text-sky-400 bg-sky-950/10 border-sky-500/25' :
                      item.condition === 'Gently Used' ? 'text-yellow-400 bg-yellow-950/10 border-yellow-500/25' :
                      'text-red-400 bg-red-950/15 border-red-500/30'
                    }`}>
                      Condition: {item.condition || 'New'}
                    </span>
                  </div>

                  {/* Faults warning if Faulty */}
                  {item.condition === 'Faulty' && item.faults_description && (
                    <div className="mb-3 p-2.5 rounded-lg bg-red-950/15 border border-red-500/25 text-red-400 text-[11px] leading-relaxed">
                      <span className="font-bold block mb-0.5">⚠️ Reported Faults:</span>
                      {item.faults_description}
                    </div>
                  )}

                  {item.description && (
                    <p className="text-xs text-text-muted line-clamp-2 mb-3">{item.description}</p>
                  )}

                  {/* Contact Shortcuts */}
                  <div className="flex gap-2 mb-3">
                    {item.contact_whatsapp && (
                      <a
                        href={`https://wa.me/${item.contact_whatsapp.replace(/\D/g, '')}`}
                        target="_blank"
                        rel="noopener"
                        className="btn-ghost flex-1 text-[10px] py-1.5 px-2 border border-emerald-500/20 bg-emerald-500/5 text-emerald-400 hover:bg-emerald-500/10 hover:border-emerald-500/30 flex items-center justify-center gap-1 rounded-md"
                      >
                        💬 WhatsApp
                      </a>
                    )}
                    {item.contact_phone && (
                      <a
                        href={`tel:${item.contact_phone}`}
                        className="btn-ghost flex-1 text-[10px] py-1.5 px-2 border border-sage-green/20 bg-sage-green/5 text-sage-green hover:bg-sage-green/10 hover:border-sage-green/30 flex items-center justify-center gap-1 rounded-md"
                      >
                        📞 Call Seller
                      </a>
                    )}
                  </div>
                  
                  {item.user_id && (
                    <p className="text-[10px] text-text-muted/60 mb-3 mt-auto">Seller ID: {item.user_id}</p>
                  )}
                  
                  {/* Actions */}
                  <div className="mt-auto flex gap-2 pt-3 border-t border-border">
                    {!item.is_approved && (
                      <button onClick={() => approveItem(item.id)} className="btn-primary flex-1 text-xs py-2 flex items-center justify-center gap-1.5">
                        <CheckCircle size={14} /> Approve
                      </button>
                    )}
                    <button onClick={() => deleteItem(item.id)} className="btn-danger text-xs py-2 px-3 flex items-center gap-1.5">
                      <XCircle size={14} />
                    </button>
                    {currentImg && (
                      <a href={currentImg} target="_blank" rel="noopener" className="btn-ghost text-xs py-2 px-3 flex items-center gap-1.5 border border-border">
                        <ExternalLink size={14} />
                      </a>
                    )}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
