import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { ShieldCheck, ShieldAlert, XCircle, CheckCircle, ExternalLink, User, Search, Filter, Clock, ChevronLeft } from "lucide-react";
import { Link } from "react-router-dom";

export default function VerificationCenter() {
  const [pendingUsers, setPendingUsers] = useState<any[]>([]);
  const [selectedUser, setSelectedUser] = useState<any | null>(null);
  const [searchQuery, setSearchQuery] = useState("");
  const [facultyFilter, setFacultyFilter] = useState("All");

  useEffect(() => {
    fetchPending();
  }, []);

  async function fetchPending() {
    const { data } = await supabase
      .from('profiles')
      .select('*')
      .eq('verification_status', 'pending')
      .order('created_at', { ascending: true });
    if (data) setPendingUsers(data);
  }

  const handleVerification = async (userId: string, status: 'verified' | 'rejected') => {
    const { error } = await supabase
      .from('profiles')
      .update({ 
        verification_status: status,
        is_verified_seller: status === 'verified'
      })
      .eq('id', userId);
    
    if (!error) {
      setPendingUsers(pendingUsers.filter(u => u.id !== userId));
      setSelectedUser(null);
    }
  };

  const filteredUsers = pendingUsers.filter(user => {
    const matchesSearch = user.full_name?.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          user.student_number?.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesFaculty = facultyFilter === "All" || user.faculty === facultyFilter;
    return matchesSearch && matchesFaculty;
  });

  const faculties = ["All", ...new Set(pendingUsers.map(u => u.faculty).filter(Boolean))];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <Link to="/" className="text-xs text-text-muted hover:text-sage-green transition-colors flex items-center gap-1">
              <ChevronLeft size={12} /> Dashboard
            </Link>
          </div>
          <h1 className="text-2xl font-bold tracking-tight">Identity Verification</h1>
          <p className="text-sm text-text-muted mt-1">Review and approve student identity documents</p>
        </div>
        <div className="badge badge-warning">
          <ShieldAlert size={12} />
          {pendingUsers.length} Pending
        </div>
      </div>

      {/* Search & Filter */}
      <div className="flex flex-col md:flex-row gap-3">
        <div className="flex-1 relative">
          <Search size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
          <input 
            type="text" 
            placeholder="Search by name or student number..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="input-field pl-10"
          />
        </div>
        <div className="relative">
          <Filter size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted pointer-events-none" />
          <select 
            value={facultyFilter}
            onChange={(e) => setFacultyFilter(e.target.value)}
            className="input-field pl-10 pr-8 min-w-[180px] appearance-none cursor-pointer"
          >
            {faculties.map(f => <option key={f} value={f}>{f}</option>)}
          </select>
        </div>
      </div>

      {/* Content */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* List */}
        <div className="lg:col-span-1 card p-0">
          <div className="p-4 border-b border-border">
            <h3 className="text-sm font-semibold">Applications ({filteredUsers.length})</h3>
          </div>
          <div className="divide-y divide-border max-h-[600px] overflow-y-auto">
            {filteredUsers.length === 0 ? (
              <div className="p-8 text-center">
                <ShieldCheck size={32} className="mx-auto text-text-muted/30 mb-3" />
                <p className="text-xs text-text-muted">No pending applications</p>
              </div>
            ) : (
              filteredUsers.map(user => (
                <div 
                  key={user.id} 
                  onClick={() => setSelectedUser(user)}
                  className={`flex items-center gap-3 px-4 py-3.5 cursor-pointer transition-colors ${
                    selectedUser?.id === user.id ? 'bg-sage-green/5 border-l-2 border-sage-green' : 'hover:bg-surface-hover'
                  }`}
                >
                  <div className="w-9 h-9 rounded-full bg-warning/10 flex items-center justify-center text-warning text-xs font-bold">
                    {user.initials || user.full_name?.charAt(0)?.toUpperCase() || "?"}
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium truncate">{user.full_name || "Unknown"}</p>
                    <p className="text-xs text-text-muted">{user.student_number || "No ID"}</p>
                  </div>
                  <Clock size={12} className="text-text-muted" />
                </div>
              ))
            )}
          </div>
        </div>

        {/* Detail Panel */}
        <div className="lg:col-span-2">
          {selectedUser ? (
            <div className="card p-6 space-y-6">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-4">
                  <div className="w-14 h-14 rounded-full bg-warning/10 flex items-center justify-center text-warning text-lg font-bold">
                    {selectedUser.initials || selectedUser.full_name?.charAt(0)?.toUpperCase() || "?"}
                  </div>
                  <div>
                    <h2 className="text-lg font-bold">{selectedUser.real_name || selectedUser.full_name}</h2>
                    <p className="text-sm text-text-muted">{selectedUser.full_name && selectedUser.real_name ? `AKA: ${selectedUser.full_name}` : ""}</p>
                    <p className="text-sm text-text-muted">{selectedUser.student_number} · {selectedUser.faculty || "No faculty"}</p>
                  </div>
                </div>
                <span className="badge badge-warning">Pending Review</span>
              </div>

              <div className="h-px bg-border"></div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-xs font-medium text-text-muted mb-2 block">Student ID</label>
                  {selectedUser.id_card_url ? (
                    <div className="card-flat overflow-hidden">
                      <img src={selectedUser.id_card_url} alt="Student ID" className="w-full h-48 object-cover" />
                      <a href={selectedUser.id_card_url} target="_blank" rel="noopener" className="flex items-center gap-2 px-3 py-2 text-xs text-sage-green hover:underline">
                        <ExternalLink size={12} /> Open full size
                      </a>
                    </div>
                  ) : (
                    <div className="card-flat h-48 flex items-center justify-center text-text-muted">
                      <p className="text-xs">No document uploaded</p>
                    </div>
                  )}
                </div>
                <div>
                  <label className="text-xs font-medium text-text-muted mb-2 block">NRC / National ID</label>
                  {selectedUser.nrc_url ? (
                    <div className="card-flat overflow-hidden">
                      <img src={selectedUser.nrc_url} alt="NRC" className="w-full h-48 object-cover" />
                      <a href={selectedUser.nrc_url} target="_blank" rel="noopener" className="flex items-center gap-2 px-3 py-2 text-xs text-sage-green hover:underline">
                        <ExternalLink size={12} /> Open full size
                      </a>
                    </div>
                  ) : (
                    <div className="card-flat h-48 flex items-center justify-center text-text-muted">
                      <p className="text-xs">No document uploaded</p>
                    </div>
                  )}
                </div>
              </div>

              <div className="h-px bg-border"></div>

              <div className="flex gap-3 justify-end">
                <button 
                  onClick={() => handleVerification(selectedUser.id, 'rejected')} 
                  className="btn-danger flex items-center gap-2 text-sm"
                >
                  <XCircle size={16} /> Reject
                </button>
                <button 
                  onClick={() => handleVerification(selectedUser.id, 'verified')} 
                  className="btn-primary flex items-center gap-2 text-sm"
                >
                  <CheckCircle size={16} /> Approve Identity
                </button>
              </div>
            </div>
          ) : (
            <div className="card p-12 text-center">
              <User size={40} className="mx-auto text-text-muted/20 mb-4" />
              <p className="text-sm text-text-muted">Select an application to review</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
