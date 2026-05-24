import { useState, useEffect } from "react";
import { BrowserRouter, Routes, Route, Link, useLocation, Navigate } from "react-router-dom";
import { supabase } from "./lib/supabase";
import { 
  LayoutDashboard,
  Users, 
  MessageSquare, 
  ShieldCheck, 
  ShoppingBag,
  HelpCircle,
  Shield,
  Zap,
  LogOut,
  Bell,
  Search,
  ChevronRight,
  Loader2
} from "lucide-react";

// --- PAGES ---
import DashboardHome from "./pages/DashboardHome";
import UserDirectory from "./pages/UserDirectory";
import FeedModerator from "./pages/FeedModerator";
import HelpDesk from "./pages/HelpDesk";
import SecurityNode from "./pages/SecurityNode";
import SentinelNode from "./pages/SentinelNode";
import CampusTradeModeration from "./pages/CampusTradeModeration";
import VerificationCenter from "./pages/VerificationCenter";
import Login from "./pages/Login";
import ResetPasswordPage from "./pages/ResetPassword";

function NavItem({ href, icon, label, isActive }: { href: string; icon: React.ReactNode; label: string; isActive: boolean }) {
  return (
    <Link 
      to={href} 
      className={`flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-all duration-200 group ${
        isActive 
          ? 'bg-sage-green/10 text-sage-green border border-sage-green/20' 
          : 'text-text-secondary hover:text-text-primary hover:bg-surface-hover'
      }`}
    >
      <span className={`${isActive ? 'text-sage-green' : 'text-text-muted group-hover:text-text-secondary'} transition-colors`}>
        {icon}
      </span>
      {label}
      {isActive && <ChevronRight size={14} className="ml-auto text-sage-green/50" />}
    </Link>
  );
}

function AppLayout({ session, role }: { session: any, role: string }) {
  const location = useLocation();

  const navSections = {
    Admin: [
      { group: "Overview", items: [
        { href: "/", icon: <LayoutDashboard size={18}/>, label: "Dashboard" },
      ]},
      { group: "Management", items: [
        { href: "/users", icon: <Users size={18}/>, label: "Users" },
        { href: "/feed", icon: <MessageSquare size={18}/>, label: "Content" },
        { href: "/campustrade", icon: <ShoppingBag size={18}/>, label: "CampusTrade" },
      ]},
      { group: "Security", items: [
        { href: "/verifications", icon: <ShieldCheck size={18}/>, label: "Verifications" },
        { href: "/security", icon: <Shield size={18}/>, label: "Alerts" },
        { href: "/sentinel", icon: <Zap size={18}/>, label: "AI Sentinel" },
      ]},
      { group: "Support", items: [
        { href: "/inquiries", icon: <HelpCircle size={18}/>, label: "Help Desk" },
      ]},
    ],
    Staff: [
      { group: "Overview", items: [
        { href: "/", icon: <LayoutDashboard size={18}/>, label: "Dashboard" },
      ]},
      { group: "Moderation", items: [
        { href: "/feed", icon: <MessageSquare size={18}/>, label: "Content" },
        { href: "/campustrade", icon: <ShoppingBag size={18}/>, label: "CampusTrade" },
        { href: "/inquiries", icon: <HelpCircle size={18}/>, label: "Help Desk" },
      ]},
    ],
  };

  return (
    <div className="min-h-screen bg-[#09090B] text-text-primary font-sans">
      <header className="h-16 border-b border-border px-6 flex items-center justify-between sticky top-0 z-50 bg-[#09090B]/80 backdrop-blur-xl">
        <div className="flex items-center gap-4">
          <div className="w-8 h-8 bg-sage-green rounded-lg flex items-center justify-center">
            <span className="text-[#09090B] font-bold text-sm">CC</span>
          </div>
          <div className="flex items-center gap-2">
            <span className="font-semibold text-sm">CampusConnect</span>
            <span className="text-text-muted text-xs">/ Admin</span>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <button className="btn-ghost flex items-center gap-2 text-xs">
            <Search size={14} />
            <span className="hidden md:inline">Search...</span>
          </button>
          
          <button className="relative p-2 rounded-lg hover:bg-surface-hover transition-colors">
            <Bell size={18} className="text-text-muted" />
          </button>

          <div className="h-6 w-px bg-border mx-1"></div>

          <div className={`badge ${role === 'Admin' ? 'badge-danger' : 'badge-success'}`}>
            <span className="w-1.5 h-1.5 rounded-full bg-current"></span>
            {role}
          </div>
        </div>
      </header>

      <div className="flex">
        <aside className="w-60 border-r border-border h-[calc(100vh-64px)] sticky top-16 hidden lg:flex flex-col">
          <nav className="flex-1 p-4 space-y-6 overflow-y-auto">
            {navSections[role as keyof typeof navSections]?.map((section: any, idx: number) => (
              <div key={idx}>
                <h3 className="section-title text-[11px] px-3 mb-2">{section.group}</h3>
                <div className="space-y-0.5">
                  {section.items.map((item: any, i: number) => (
                    <NavItem 
                      key={i} 
                      href={item.href} 
                      icon={item.icon} 
                      label={item.label}
                      isActive={location.pathname === item.href}
                    />
                  ))}
                </div>
              </div>
            ))}
          </nav>

          <div className="p-4 border-t border-border">
            <div className="flex items-center gap-3 px-3 py-2 mb-3">
              <div className="w-8 h-8 rounded-full bg-sage-green/20 flex items-center justify-center text-sage-green text-xs font-bold">
                {session?.user?.email?.charAt(0).toUpperCase()}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium truncate">{session?.user?.email?.split('@')[0]}</p>
                <p className="text-xs text-text-muted truncate">Active Session</p>
              </div>
            </div>
            <button 
              onClick={async () => {
                await supabase.auth.signOut();
                setSession(null);
              }}
              className="btn-ghost w-full flex items-center gap-2 text-xs justify-center text-danger hover:text-danger hover:bg-danger/10 hover:border-danger/20"
            >
              <LogOut size={14} />
              Sign Out
            </button>
          </div>
        </aside>

        <main className="flex-1 p-6 lg:p-8 min-h-[calc(100vh-64px)] overflow-y-auto">
          <div className="max-w-6xl mx-auto animate-page">
            <Routes>
              <Route path="/" element={<DashboardHome role={role} />} />
              <Route path="/users" element={<UserDirectory />} />
              <Route path="/feed" element={<FeedModerator />} />
              <Route path="/inquiries" element={<HelpDesk />} />
              <Route path="/security" element={<SecurityNode />} />
              <Route path="/sentinel" element={<SentinelNode />} />
              <Route path="/campustrade" element={<CampusTradeModeration />} />
              <Route path="/verifications" element={<VerificationCenter />} />
              <Route path="/reset-password" element={<ResetPasswordPage />} />
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </div>
        </main>
      </div>
    </div>
  );
}

export default function App() {
  const [session, setSession] = useState<any>(null);
  const [loading, setLoading] = useState(true);
  const [role, setRole] = useState("Admin");

  useEffect(() => {
    supabase.auth.getSession().then(({ data: { session } }) => {
      setSession(session);
      setLoading(false);
    });

    const { data: { subscription } } = supabase.auth.onAuthStateChange((_event, session) => {
      setSession(session);
    });

    return () => subscription.unsubscribe();
  }, []);

  if (loading) {
    return (
      <div className="min-h-screen bg-[#09090B] flex items-center justify-center">
        <Loader2 className="text-sage-green animate-spin" size={32} />
      </div>
    );
  }

  if (!session) {
    return <Login onLogin={(s) => setSession(s)} />;
  }

  return (
    <BrowserRouter>
      <AppLayout session={session} role={role} />
    </BrowserRouter>
  );
}
