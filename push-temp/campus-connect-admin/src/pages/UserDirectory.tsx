import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { Users, Search, Filter, ChevronLeft, GraduationCap, Clock, ShieldCheck, ShieldAlert, Ban, ChevronRight } from "lucide-react";
import { Link } from "react-router-dom";

export default function UserDirectory() {
  const [users, setUsers] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState("");
  const [facultyFilter, setFacultyFilter] = useState("All");
  const [selectedUser, setSelectedUser] = useState<any | null>(null);

  useEffect(() => {
    fetchUsers();
  }, []);

  async function fetchUsers() {
    const { data } = await supabase
      .from('profiles')
      .select('*')
      .order('created_at', { ascending: false });
    if (data) setUsers(data);
    setIsLoading(false);
  }

  const getStatusLabel = (user: any) => {
    if (user.role === 'admin') return { label: 'Administrator', style: 'badge-danger' };
    if (user.is_verified_seller) return { label: 'Verified Trader', style: 'badge-success' };
    if (user.verification_status === 'pending') return { label: 'Awaiting Review', style: 'badge-warning' };
    if (user.verification_status === 'rejected') return { label: 'Review Declined', style: 'badge-danger' };
    return { label: 'Student', style: 'bg-surface text-text-muted border border-border' };
  };

  const filteredUsers = users.filter(user => {
    const matchesSearch = user.full_name?.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          user.student_number?.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesFaculty = facultyFilter === "All" || user.faculty === facultyFilter;
    return matchesSearch && matchesFaculty;
  });

  const faculties = ["All", ...new Set(users.map(u => u.faculty).filter(Boolean))];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <Link to="/" className="text-xs text-text-muted hover:text-sage-green transition-colors flex items-center gap-1 mb-1">
            <ChevronLeft size={12} /> Dashboard
          </Link>
          <h1 className="text-2xl font-bold tracking-tight">User Directory</h1>
          <p className="text-sm text-text-muted mt-1">Manage registered campus members</p>
        </div>
        <span className="badge badge-info">
          <Users size={12} /> {users.length} Members
        </span>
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
        {/* User Table */}
        <div className="lg:col-span-2 card p-0">
          <div className="p-4 border-b border-border flex items-center justify-between">
            <h3 className="text-sm font-semibold">All Members ({filteredUsers.length})</h3>
          </div>
          
          {isLoading ? (
            <div className="p-8 text-center text-text-muted text-sm">Loading...</div>
          ) : (
            <div className="divide-y divide-border max-h-[650px] overflow-y-auto">
              {filteredUsers.map(user => {
                const status = getStatusLabel(user);
                return (
                  <div 
                    key={user.id} 
                    onClick={() => setSelectedUser(user)}
                    className={`flex items-center gap-4 px-5 py-3.5 cursor-pointer transition-colors ${
                      selectedUser?.id === user.id ? 'bg-sage-green/5 border-l-2 border-sage-green' : 'hover:bg-surface-hover'
                    }`}
                  >
                    <div className="w-10 h-10 rounded-full bg-sage-green/10 border border-sage-green/20 flex items-center justify-center text-sage-green text-xs font-bold">
                      {user.initials || user.full_name?.charAt(0)?.toUpperCase() || "?"}
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium truncate">{user.full_name || "Unknown"}</p>
                      <div className="flex items-center gap-3">
                        <span className="text-xs text-text-muted">{user.student_number || "—"}</span>
                        {user.faculty && (
                          <span className="text-xs text-text-muted flex items-center gap-1">
                            <GraduationCap size={10} /> {user.faculty}
                          </span>
                        )}
                      </div>
                    </div>
                    <span className={`badge text-[10px] ${status.style}`}>{status.label}</span>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Detail Panel */}
        <div>
          {selectedUser ? (
            <div className="card p-5 space-y-5">
              <div className="text-center">
                <div className="w-16 h-16 rounded-full bg-sage-green/10 border-2 border-sage-green/30 flex items-center justify-center text-sage-green text-xl font-bold mx-auto mb-3">
                  {selectedUser.initials || selectedUser.full_name?.charAt(0)?.toUpperCase() || "?"}
                </div>
                <h2 className="font-bold text-lg">{selectedUser.full_name}</h2>
                <p className="text-xs text-text-muted">{selectedUser.student_number || "No student number"}</p>
                <div className="mt-2">
                  <span className={`badge text-[10px] ${getStatusLabel(selectedUser).style}`}>
                    {getStatusLabel(selectedUser).label}
                  </span>
                </div>
              </div>

              <div className="h-px bg-border"></div>

              <div className="space-y-3">
                <div className="flex justify-between">
                  <span className="text-xs text-text-muted">Faculty</span>
                  <span className="text-xs font-medium">{selectedUser.faculty || "Not set"}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-xs text-text-muted">Role</span>
                  <span className="text-xs font-medium capitalize">{selectedUser.role || "Student"}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-xs text-text-muted">Joined</span>
                  <span className="text-xs font-medium">
                    {selectedUser.created_at ? new Date(selectedUser.created_at).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' }) : "—"}
                  </span>
                </div>
                <div className="flex justify-between">
                  <span className="text-xs text-text-muted">Trading Status</span>
                  <span className="text-xs font-medium">
                    {selectedUser.is_verified_seller ? "✅ Approved" : "Not a trader"}
                  </span>
                </div>
              </div>

              <div className="h-px bg-border"></div>

              <div className="space-y-2">
                <Link to="/verifications" className="btn-ghost w-full flex items-center gap-2 text-xs justify-center border border-border">
                  <ShieldCheck size={14} /> View Documents
                </Link>
                
                <button 
                  onClick={async () => {
                    if (confirm(`Are you absolutely sure you want to delete ${selectedUser.full_name}? This action cannot be undone.`)) {
                      try {
                        const { error } = await supabase.from('profiles').delete().eq('id', selectedUser.id);
                        if (error) throw error;
                        alert('User profile removed successfully. (Note: Auth account deletion requires Service Role)');
                        setSelectedUser(null);
                        fetchUsers();
                      } catch (err: any) {
                        alert('Error deleting user: ' + err.message);
                      }
                    }
                  }}
                  className="btn-ghost w-full flex items-center gap-2 text-xs justify-center text-danger hover:bg-danger/10 border border-danger/20"
                >
                  <Ban size={14} /> Delete Member Account
                </button>
              </div>
            </div>
          ) : (
            <div className="card p-12 text-center">
              <Users size={32} className="mx-auto text-text-muted/20 mb-3" />
              <p className="text-sm text-text-muted">Select a member to view details</p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
