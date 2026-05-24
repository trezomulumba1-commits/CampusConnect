import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { Link } from "react-router-dom";
import { 
  Users, 
  Megaphone, 
  ShieldAlert,
  Calendar,
  ArrowUpRight,
  ArrowDownRight,
  UserPlus,
  ShoppingBag,
  ShieldCheck,
  TrendingUp,
  Clock,
  Send,
  X,
  AlertTriangle,
  CheckCircle2,
  ChevronRight
} from "lucide-react";

export default function DashboardHome({ role }: { role: string }) {
  const [stats, setStats] = useState({
    totalUsers: 0,
    announcements: 0,
    events: 0,
    pendingVerifications: 0,
    marketItems: 0
  });

  const [isLoading, setIsLoading] = useState(true);
  const [showBroadcast, setShowBroadcast] = useState(false);
  const [broadcastData, setBroadcastData] = useState({ title: "", message: "", source: "Admin" });
  const [recentUsers, setRecentUsers] = useState<any[]>([]);

  useEffect(() => {
    async function fetchData() {
      const [usersRes, annRes, evtRes, verRes, mktRes, usersListRes] = await Promise.all([
        supabase.from('profiles').select('*', { count: 'exact', head: true }),
        supabase.from('announcements').select('*', { count: 'exact', head: true }),
        supabase.from('events').select('*', { count: 'exact', head: true }),
        supabase.from('profiles').select('*', { count: 'exact', head: true }).eq('verification_status', 'pending'),
        supabase.from('campustrade_items').select('*', { count: 'exact', head: true }),
        supabase.from('profiles').select('*').order('created_at', { ascending: false }).limit(5)
      ]);

      setStats({
        totalUsers: usersRes.count || 0,
        announcements: annRes.count || 0,
        events: evtRes.count || 0,
        pendingVerifications: verRes.count || 0,
        marketItems: mktRes.count || 0
      });

      if (usersListRes.data) setRecentUsers(usersListRes.data);
      setIsLoading(false);
    }
    fetchData();
  }, []);

  async function handleBroadcast() {
    if (!broadcastData.title || !broadcastData.message) return;
    setIsLoading(true);
    const { error } = await supabase.from('announcements').insert([{
      ...broadcastData,
      date_posted: Date.now(),
      is_global: true
    }]);

    if (!error) {
      setBroadcastData({ title: "", message: "", source: "Admin" });
      setShowBroadcast(false);
      const { count } = await supabase.from('announcements').select('*', { count: 'exact', head: true });
      setStats(prev => ({ ...prev, announcements: count || 0 }));
    }
    setIsLoading(false);
  }

  const statCards = [
    { label: "Total Users", value: stats.totalUsers, icon: <Users size={20} />, color: "text-sage-green", bgColor: "bg-sage-green/10", trend: "+12%", up: true },
    { label: "Announcements", value: stats.announcements, icon: <Megaphone size={20} />, color: "text-info", bgColor: "bg-info/10", trend: "Active", up: true },
    { label: "Events", value: stats.events, icon: <Calendar size={20} />, color: "text-warning", bgColor: "bg-warning/10", trend: `${stats.events} total`, up: true },
    { label: "Pending Reviews", value: stats.pendingVerifications, icon: <ShieldCheck size={20} />, color: "text-danger", bgColor: "bg-danger/10", trend: "Needs action", up: false },
  ];

  return (
    <div className="space-y-8">
      
      {/* --- BROADCAST MODAL --- */}
      {showBroadcast && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm z-[100] flex items-center justify-center p-6">
          <div className="card bg-surface-elevated max-w-lg w-full p-0 overflow-hidden">
            <div className="flex items-center justify-between p-5 border-b border-border">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 bg-sage-green/10 rounded-lg flex items-center justify-center text-sage-green">
                  <Megaphone size={20} />
                </div>
                <div>
                  <h2 className="font-semibold">New Broadcast</h2>
                  <p className="text-xs text-text-muted">Send to all campus users</p>
                </div>
              </div>
              <button onClick={() => setShowBroadcast(false)} className="p-2 rounded-lg hover:bg-surface-hover transition-colors">
                <X size={18} className="text-text-muted" />
              </button>
            </div>
            <div className="p-5 space-y-4">
              <div>
                <label className="text-xs font-medium text-text-muted mb-1.5 block">Title</label>
                <input 
                  className="input-field"
                  placeholder="Announcement title..."
                  value={broadcastData.title}
                  onChange={(e) => setBroadcastData({...broadcastData, title: e.target.value})}
                />
              </div>
              <div>
                <label className="text-xs font-medium text-text-muted mb-1.5 block">Message</label>
                <textarea 
                  className="input-field h-32 resize-none"
                  placeholder="Write your announcement..."
                  value={broadcastData.message}
                  onChange={(e) => setBroadcastData({...broadcastData, message: e.target.value})}
                />
              </div>
            </div>
            <div className="p-5 border-t border-border flex gap-3 justify-end">
              <button onClick={() => setShowBroadcast(false)} className="btn-ghost text-sm">Cancel</button>
              <button onClick={handleBroadcast} className="btn-primary text-sm flex items-center gap-2">
                <Send size={14} /> Send Broadcast
              </button>
            </div>
          </div>
        </div>
      )}

      {/* --- PAGE HEADER --- */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Dashboard</h1>
          <p className="text-sm text-text-muted mt-1">Overview of your campus platform</p>
        </div>
        {role === 'Admin' && (
          <button onClick={() => setShowBroadcast(true)} className="btn-primary text-sm flex items-center gap-2">
            <Megaphone size={16} /> New Broadcast
          </button>
        )}
      </div>

      {/* --- STAT CARDS --- */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {statCards.map((stat, i) => (
          <div key={i} className="card p-5 cursor-pointer">
            <div className="flex items-center justify-between mb-4">
              <span className="text-xs font-medium text-text-muted">{stat.label}</span>
              <div className={`w-9 h-9 ${stat.bgColor} rounded-lg flex items-center justify-center ${stat.color}`}>
                {stat.icon}
              </div>
            </div>
            <div className="flex items-end justify-between">
              <span className="text-3xl font-bold tracking-tight">{isLoading ? "—" : stat.value}</span>
              <span className={`text-xs font-medium flex items-center gap-0.5 ${stat.up ? 'text-sage-green' : 'text-danger'}`}>
                {stat.up ? <ArrowUpRight size={12} /> : <ArrowDownRight size={12} />}
                {stat.trend}
              </span>
            </div>
          </div>
        ))}
      </div>

      {/* --- MAIN GRID --- */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Recent Users */}
        <div className="lg:col-span-2 card p-0">
          <div className="flex items-center justify-between p-5 border-b border-border">
            <div className="flex items-center gap-3">
              <UserPlus size={18} className="text-text-muted" />
              <h2 className="font-semibold text-sm">Recent Users</h2>
            </div>
            <Link to="/users" className="text-xs text-sage-green font-medium hover:underline flex items-center gap-1">
              View all <ChevronRight size={12} />
            </Link>
          </div>
          
          <div className="divide-y divide-border">
            {isLoading ? (
              <div className="p-8 text-center text-text-muted text-sm">Loading...</div>
            ) : recentUsers.length === 0 ? (
              <div className="p-8 text-center text-text-muted text-sm">No users yet</div>
            ) : (
              recentUsers.map((user, i) => (
                <div key={i} className="flex items-center gap-4 px-5 py-3.5 hover:bg-surface-hover transition-colors">
                  <div className="w-9 h-9 rounded-full bg-sage-green/10 border border-sage-green/20 flex items-center justify-center text-sage-green text-xs font-bold">
                    {user.initials || user.full_name?.charAt(0)?.toUpperCase() || "?"}
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium truncate">{user.full_name || "Anonymous"}</p>
                    <p className="text-xs text-text-muted truncate">{user.faculty || "No faculty"}</p>
                  </div>
                  <div className="text-right">
                    <p className="text-xs text-text-muted flex items-center gap-1">
                      <Clock size={10} />
                      {user.created_at ? new Date(user.created_at).toLocaleDateString() : "—"}
                    </p>
                  </div>
                  <span className={`badge text-[10px] ${
                    user.verification_status === 'verified' ? 'badge-success' : 
                    user.verification_status === 'pending' ? 'badge-warning' : 'bg-surface text-text-muted border border-border'
                  }`}>
                    {user.verification_status || "Unverified"}
                  </span>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Quick Actions */}
        <div className="space-y-4">
          {/* System Status */}
          <div className="card p-5">
            <h3 className="text-sm font-semibold mb-4 flex items-center gap-2">
              <TrendingUp size={16} className="text-sage-green" />
              System Status
            </h3>
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-xs text-text-muted">Database</span>
                <span className="badge badge-success text-[10px]">
                  <CheckCircle2 size={10} /> Connected
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-xs text-text-muted">Auth Service</span>
                <span className="badge badge-success text-[10px]">
                  <CheckCircle2 size={10} /> Active
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-xs text-text-muted">Storage</span>
                <span className="badge badge-success text-[10px]">
                  <CheckCircle2 size={10} /> Online
                </span>
              </div>
              <div className="h-px bg-border my-2"></div>
              <div className="flex items-center justify-between">
                <span className="text-xs text-text-muted">Pending Verifications</span>
                <span className={`badge text-[10px] ${stats.pendingVerifications > 0 ? 'badge-warning' : 'badge-success'}`}>
                  {stats.pendingVerifications > 0 ? <AlertTriangle size={10} /> : <CheckCircle2 size={10} />}
                  {stats.pendingVerifications}
                </span>
              </div>
            </div>
          </div>

          {/* Quick Links */}
          <div className="card p-5">
            <h3 className="text-sm font-semibold mb-4">Quick Actions</h3>
            <div className="space-y-2">
              <Link to="/verifications" className="flex items-center gap-3 p-3 rounded-lg hover:bg-surface-hover transition-colors group">
                <div className="w-8 h-8 bg-warning/10 rounded-lg flex items-center justify-center text-warning">
                  <ShieldCheck size={16} />
                </div>
                <div className="flex-1">
                  <p className="text-sm font-medium">Review Verifications</p>
                  <p className="text-xs text-text-muted">{stats.pendingVerifications} pending</p>
                </div>
                <ChevronRight size={14} className="text-text-muted group-hover:text-text-primary transition-colors" />
              </Link>
              <Link to="/campustrade" className="flex items-center gap-3 p-3 rounded-lg hover:bg-surface-hover transition-colors group">
                <div className="w-8 h-8 bg-sage-green/10 rounded-lg flex items-center justify-center text-sage-green">
                  <ShoppingBag size={16} />
                </div>
                <div className="flex-1">
                  <p className="text-sm font-medium">CampusTrade</p>
                  <p className="text-xs text-text-muted">{stats.marketItems} listings</p>
                </div>
                <ChevronRight size={14} className="text-text-muted group-hover:text-text-primary transition-colors" />
              </Link>
              <Link to="/security" className="flex items-center gap-3 p-3 rounded-lg hover:bg-surface-hover transition-colors group">
                <div className="w-8 h-8 bg-danger/10 rounded-lg flex items-center justify-center text-danger">
                  <ShieldAlert size={16} />
                </div>
                <div className="flex-1">
                  <p className="text-sm font-medium">Security Alerts</p>
                  <p className="text-xs text-text-muted">Monitor SOS</p>
                </div>
                <ChevronRight size={14} className="text-text-muted group-hover:text-text-primary transition-colors" />
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
