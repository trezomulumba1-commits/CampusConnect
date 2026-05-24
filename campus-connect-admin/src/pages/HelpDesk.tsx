import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { HelpCircle, ChevronLeft, Send, CheckCircle2, Clock, User, Filter, Search, MessageSquare, AlertCircle } from "lucide-react";
import { Link } from "react-router-dom";

export default function HelpDesk() {
  const [inquiries, setInquiries] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState("");
  const [statusFilter, setStatusFilter] = useState("All");

  useEffect(() => {
    fetchInquiries();
  }, []);

  async function fetchInquiries() {
    const { data } = await supabase
      .from('inquiries')
      .select('*, profiles(full_name, student_number)')
      .order('created_at', { ascending: false });
    if (data) setInquiries(data);
    setIsLoading(false);
  }

  const markResolved = async (id: string) => {
    const { error } = await supabase
      .from('inquiries')
      .update({ status: 'resolved' })
      .eq('id', id);
    if (!error) {
      setInquiries(inquiries.map(inq => inq.id === id ? { ...inq, status: 'resolved' } : inq));
    }
  };

  const filteredInquiries = inquiries.filter(inq => {
    const matchesSearch = inq.message?.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          inq.profiles?.full_name?.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesStatus = statusFilter === "All" || inq.status === statusFilter;
    return matchesSearch && matchesStatus;
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <Link to="/" className="text-xs text-text-muted hover:text-sage-green transition-colors flex items-center gap-1 mb-1">
            <ChevronLeft size={12} /> Dashboard
          </Link>
          <h1 className="text-2xl font-bold tracking-tight">Help Desk Operations</h1>
          <p className="text-sm text-text-muted mt-1">Manage and respond to student inquiries</p>
        </div>
        <div className="flex gap-2">
           <span className="badge badge-warning">
             <AlertCircle size={12} /> {inquiries.filter(i => i.status !== 'resolved').length} Active
           </span>
        </div>
      </div>

      {/* Search & Filter */}
      <div className="flex flex-col md:flex-row gap-3">
        <div className="flex-1 relative">
          <Search size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
          <input 
            type="text" 
            placeholder="Search inquiries or students..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-field pl-10"
          />
        </div>
        <div className="relative">
          <Filter size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted pointer-events-none" />
          <select 
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="input-field pl-10 pr-8 min-w-[160px] appearance-none cursor-pointer"
          >
            <option value="All">All Inquiries</option>
            <option value="pending">Pending</option>
            <option value="resolved">Resolved</option>
          </select>
        </div>
      </div>

      {/* Content */}
      {isLoading ? (
        <div className="card p-12 text-center text-text-muted text-sm">Loading inquiries...</div>
      ) : filteredInquiries.length === 0 ? (
        <div className="card p-12 text-center">
          <HelpCircle size={40} className="mx-auto text-text-muted/20 mb-4" />
          <p className="text-sm text-text-muted">No inquiries found in this queue</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {filteredInquiries.map((inq) => (
            <div key={inq.id} className={`card flex flex-col ${inq.status === 'resolved' ? 'opacity-60' : ''}`}>
              <div className="p-5 border-b border-border flex justify-between items-start">
                <div className="flex items-center gap-3">
                  <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${inq.status === 'resolved' ? 'bg-sage-green/10 text-sage-green' : 'bg-warning/10 text-warning'}`}>
                    <MessageSquare size={18} />
                  </div>
                  <div>
                    <h3 className="text-sm font-semibold truncate max-w-[150px]">{inq.category || 'General Support'}</h3>
                    <p className="text-[10px] text-text-muted uppercase tracking-wider">{inq.profiles?.full_name || 'Student'}</p>
                  </div>
                </div>
                <span className={`badge text-[10px] ${inq.status === 'resolved' ? 'badge-success' : 'badge-warning'}`}>
                  {inq.status === 'resolved' ? 'Resolved' : 'Pending'}
                </span>
              </div>
              
              <div className="p-5 flex-1">
                <p className="text-sm text-text-primary leading-relaxed italic">"{inq.message}"</p>
                <div className="mt-4 flex items-center gap-2 text-xs text-text-muted">
                  <Clock size={12} />
                  {new Date(inq.created_at).toLocaleDateString('en-GB', { day: 'numeric', month: 'short' })} • {new Date(inq.created_at).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                </div>
              </div>

              <div className="p-4 bg-surface/50 border-t border-border flex gap-2">
                <button className="flex-1 btn-primary text-xs py-2 flex items-center justify-center gap-2">
                   <Send size={14} /> Reply
                </button>
                {inq.status !== 'resolved' && (
                  <button 
                    onClick={() => markResolved(inq.id)}
                    className="btn-ghost text-xs py-2 px-4 border border-border"
                  >
                    <CheckCircle2 size={16} />
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
