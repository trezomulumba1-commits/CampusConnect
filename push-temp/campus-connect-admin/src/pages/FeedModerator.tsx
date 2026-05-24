import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { Megaphone, Calendar, Trash2, Search, Filter, ChevronLeft, Eye, Clock, Plus, X, Image as ImageIcon } from "lucide-react";
import { Link } from "react-router-dom";

export default function FeedModerator() {
  const [feed, setFeed] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isCreating, setIsCreating] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [typeFilter, setTypeFilter] = useState("All");
  const [selectedFile, setSelectedFile] = useState<File | null>(null);

  const [newItem, setNewItem] = useState({
    title: "",
    content: "",
    type: "Announcement",
    location: "",
    date: "",
    time: "",
    image_url: ""
  });

  useEffect(() => {
    fetchFeed();
  }, []);

  async function fetchFeed() {
    setIsLoading(true);
    const [annRes, eveRes] = await Promise.all([
      supabase.from('announcements').select('*').order('date_posted', { ascending: false }),
      supabase.from('events').select('*').order('date_posted', { ascending: false })
    ]);

    const combined = [
      ...(annRes.data || []).map(a => ({ ...a, _type: 'Announcement', _content: a.message })),
      ...(eveRes.data || []).map(e => ({ ...e, _type: 'Event', _content: e.description }))
    ].sort((a, b) => (b.date_posted || 0) - (a.date_posted || 0));

    setFeed(combined);
    setIsLoading(false);
  }

  const handleUpload = async (file: File): Promise<string | null> => {
    try {
      setUploading(true);
      const fileExt = file.name.split('.').pop();
      const fileName = `${Date.now()}_${Math.random().toString(36).slice(2)}.${fileExt}`;
      const filePath = `feed/${fileName}`;

      const { error: uploadError } = await supabase.storage
        .from('campustrade')
        .upload(filePath, file);

      if (uploadError) throw uploadError;

      const { data } = supabase.storage
        .from('campustrade')
        .getPublicUrl(filePath);

      return data.publicUrl;
    } catch (error: any) {
      console.error('Storage upload error:', error);
      alert('Error uploading image: ' + error.message);
      return null;
    } finally {
      setUploading(false);
    }
  };

  const handleCreate = async () => {
    try {
      setUploading(true);
      let finalImageUrl = newItem.image_url;

      if (selectedFile) {
        const uploadedUrl = await handleUpload(selectedFile);
        if (uploadedUrl) finalImageUrl = uploadedUrl;
        else return;
      }

      const table = newItem.type === 'Announcement' ? 'announcements' : 'events';
      const payload: any = {
        title: newItem.title,
        date_posted: Date.now(),
        image_url: finalImageUrl,
        source: "Admin Dashboard"
      };

      if (newItem.type === 'Announcement') {
        payload.message = newItem.content;
      } else {
        payload.description = newItem.content;
        payload.location = newItem.location;
        payload.date = newItem.date;
        payload.time = newItem.time;
      }

      const { error } = await supabase.from(table).insert([payload]);

      if (!error) {
        setIsCreating(false);
        setNewItem({ title: "", content: "", type: "Announcement", location: "", date: "", time: "", image_url: "" });
        setSelectedFile(null);
        fetchFeed();
      } else {
        alert('Error creating content: ' + error.message);
      }
    } catch (err: any) {
      alert('Critical Error: ' + err.message);
    } finally {
      setUploading(false);
    }
  };

  const deleteEntry = async (item: any) => {
    const table = item._type === 'Announcement' ? 'announcements' : 'events';
    const { error } = await supabase.from(table).delete().eq('id', item.id);
    if (!error) {
      setFeed(feed.filter(f => f.id !== item.id));
    }
  };

  const filteredFeed = feed.filter(item => {
    const matchesSearch = item.title?.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          item._content?.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesType = typeFilter === "All" || item._type === typeFilter;
    return matchesSearch && matchesType;
  });

  const formatDate = (timestamp: number) => {
    if (!timestamp) return "Unknown";
    const d = new Date(timestamp);
    return d.toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' }) + 
           ' at ' + d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };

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
                  <h2 className="font-semibold">New {newItem.type}</h2>
                  <p className="text-xs text-text-muted">Broadcast to all students</p>
                </div>
              </div>
              <button onClick={() => setIsCreating(false)} className="p-2 rounded-lg hover:bg-surface-hover transition-colors">
                <X size={18} className="text-text-muted" />
              </button>
            </div>
            <div className="p-5 space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Type</label>
                  <div className="flex gap-2">
                    <button 
                      onClick={() => setNewItem({...newItem, type: 'Announcement'})}
                      className={`flex-1 py-2 text-xs rounded-lg border transition-all ${newItem.type === 'Announcement' ? 'bg-info/10 border-info text-info font-bold' : 'border-border text-text-muted'}`}
                    >
                      Announcement
                    </button>
                    <button 
                      onClick={() => setNewItem({...newItem, type: 'Event'})}
                      className={`flex-1 py-2 text-xs rounded-lg border transition-all ${newItem.type === 'Event' ? 'bg-sage-green/10 border-sage-green text-sage-green font-bold' : 'border-border text-text-muted'}`}
                    >
                      Event
                    </button>
                  </div>
                </div>
                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Title</label>
                  <input className="input-field" placeholder="Headline..." value={newItem.title} onChange={e => setNewItem({...newItem, title: e.target.value})} />
                </div>
                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Message / Description</label>
                  <textarea className="input-field h-24 resize-none" placeholder="Content details..." value={newItem.content} onChange={e => setNewItem({...newItem, content: e.target.value})} />
                </div>
                
                {newItem.type === 'Event' && (
                  <>
                    <div className="col-span-2">
                      <label className="text-xs font-medium text-text-muted mb-1.5 block">Location</label>
                      <input className="input-field" placeholder="e.g. Great Hall" value={newItem.location} onChange={e => setNewItem({...newItem, location: e.target.value})} />
                    </div>
                    <div>
                      <label className="text-xs font-medium text-text-muted mb-1.5 block">Date</label>
                      <input className="input-field" type="date" value={newItem.date} onChange={e => setNewItem({...newItem, date: e.target.value})} />
                    </div>
                    <div>
                      <label className="text-xs font-medium text-text-muted mb-1.5 block">Time</label>
                      <input className="input-field" type="time" value={newItem.time} onChange={e => setNewItem({...newItem, time: e.target.value})} />
                    </div>
                  </>
                )}

                <div className="col-span-2">
                  <label className="text-xs font-medium text-text-muted mb-1.5 block">Post Image</label>
                  <div className="flex items-center gap-3">
                    <input 
                      type="file" 
                      accept="image/*"
                      onChange={(e) => setSelectedFile(e.target.files?.[0] || null)}
                      className="hidden" 
                      id="post-file-upload"
                    />
                    <label 
                      htmlFor="post-file-upload" 
                      className="btn-ghost flex-1 text-xs py-3 border-dashed border-border flex items-center justify-center gap-2 cursor-pointer hover:border-sage-green transition-colors"
                    >
                      <ImageIcon size={14} /> 
                      {selectedFile ? selectedFile.name : "Select Image from Computer"}
                    </label>
                  </div>
                  {uploading && <p className="text-[10px] text-sage-green mt-1 animate-pulse italic">Processing...</p>}
                </div>
              </div>
            </div>
            <div className="p-5 border-t border-border flex gap-3 justify-end">
              <button onClick={() => setIsCreating(false)} className="btn-ghost text-sm">Cancel</button>
              <button onClick={handleCreate} disabled={uploading} className="btn-primary text-sm flex items-center gap-2">
                {uploading ? <Clock className="animate-spin" size={14} /> : <Plus size={14} />} 
                {newItem.type === 'Announcement' ? 'Post Announcement' : 'Create Event'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <Link to="/" className="text-xs text-text-muted hover:text-sage-green transition-colors flex items-center gap-1 mb-1">
            <ChevronLeft size={12} /> Dashboard
          </Link>
          <h1 className="text-2xl font-bold tracking-tight">Content Management</h1>
          <p className="text-sm text-text-muted mt-1">Review and manage campus announcements and events</p>
        </div>
        <button onClick={() => setIsCreating(true)} className="btn-primary text-sm flex items-center gap-2">
          <Plus size={16} /> New Content
        </button>
      </div>

      {/* Search & Filter */}
      <div className="flex flex-col md:flex-row gap-3">
        <div className="flex-1 relative">
          <Search size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
          <input 
            type="text" 
            placeholder="Search content..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-field pl-10"
          />
        </div>
        <div className="relative">
          <Filter size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted pointer-events-none" />
          <select 
            value={typeFilter}
            onChange={(e) => setTypeFilter(e.target.value)}
            className="input-field pl-10 pr-8 min-w-[160px] appearance-none cursor-pointer"
          >
            <option value="All">All Types</option>
            <option value="Announcement">Announcements</option>
            <option value="Event">Events</option>
          </select>
        </div>
      </div>

      {/* Feed List */}
      {isLoading ? (
        <div className="card p-12 text-center text-text-muted text-sm">Loading content...</div>
      ) : filteredFeed.length === 0 ? (
        <div className="card p-12 text-center">
          <Megaphone size={40} className="mx-auto text-text-muted/20 mb-4" />
          <p className="text-sm text-text-muted">No content found</p>
        </div>
      ) : (
        <div className="space-y-3">
          {filteredFeed.map((item) => (
            <div key={item.id} className="card p-5 flex items-start gap-4">
              {/* Icon */}
              <div className={`w-10 h-10 rounded-lg flex items-center justify-center shrink-0 ${
                item._type === 'Announcement' ? 'bg-info/10 text-info' : 'bg-sage-green/10 text-sage-green'
              }`}>
                {item._type === 'Announcement' ? <Megaphone size={18} /> : <Calendar size={18} />}
              </div>
              
              {/* Content */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <span className={`badge text-[10px] ${item._type === 'Announcement' ? 'badge-info' : 'badge-success'}`}>
                    {item._type}
                  </span>
                  <span className="text-xs text-text-muted flex items-center gap-1">
                    <Clock size={10} /> {formatDate(item.date_posted)}
                  </span>
                </div>
                <h3 className="font-semibold text-sm mb-1">{item.title}</h3>
                <p className="text-xs text-text-muted line-clamp-2">{item._content}</p>
                
                {/* Event details */}
                {item._type === 'Event' && (
                  <div className="flex gap-4 mt-2">
                    {item.location && <span className="text-[11px] text-text-muted">📍 {item.location}</span>}
                    {item.date && <span className="text-[11px] text-text-muted">📅 {item.date}</span>}
                    {item.time && <span className="text-[11px] text-text-muted">🕐 {item.time}</span>}
                  </div>
                )}

                {item.source && <p className="text-[11px] text-text-muted mt-1.5">Posted by: {item.source}</p>}
                
                {/* Image Preview */}
                {item.image_url && (
                  <div className="mt-3 rounded-lg overflow-hidden border border-border h-32 w-48">
                    <img src={item.image_url} alt="Preview" className="w-full h-full object-cover" />
                  </div>
                )}
              </div>

              {/* Actions */}
              <div className="flex gap-2 shrink-0">
                {item.image_url && (
                  <a href={item.image_url} target="_blank" rel="noopener" className="btn-ghost text-xs p-2 border border-border">
                    <Eye size={14} />
                  </a>
                )}
                <button 
                  onClick={() => { if (confirm('Remove this content permanently?')) deleteEntry(item); }}
                  className="btn-danger text-xs p-2"
                >
                  <Trash2 size={14} />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
