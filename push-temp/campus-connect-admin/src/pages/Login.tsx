import { useState } from "react";
import { supabase } from "../lib/supabase";
import { Shield, Lock, Mail, AlertCircle, Loader2 } from "lucide-react";

export default function Login({ onLogin }: { onLogin: (session: any) => void }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    const { data, error: loginError } = await supabase.auth.signInWithPassword({
      email,
      password
    });

    if (loginError) {
      setError(loginError.message);
      setLoading(false);
    } else {
      onLogin(data.session);
    }
  };

  return (
    <div className="min-h-screen bg-[#09090B] flex items-center justify-center p-6 font-sans">
      <div className="max-w-md w-full space-y-8 animate-page">
        <div className="text-center">
          <div className="w-16 h-16 bg-sage-green rounded-2xl flex items-center justify-center mx-auto mb-6 shadow-[0_0_40px_rgba(132,169,140,0.2)]">
            <Shield size={32} className="text-[#09090B]" />
          </div>
          <h1 className="text-3xl font-bold tracking-tight text-text-primary">CampusConnect</h1>
          <p className="text-text-muted mt-2">Administrative Command Center</p>
        </div>

        <div className="card p-8 shadow-2xl">
          <form onSubmit={handleLogin} className="space-y-6">
            <div>
              <label className="text-xs font-semibold text-text-muted uppercase tracking-widest mb-2 block">Admin Email</label>
              <div className="relative">
                <Mail size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
                <input 
                  type="email" 
                  required
                  className="input-field pl-10"
                  placeholder="admin@campusconnect.edu"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                />
              </div>
            </div>

            <div>
              <label className="text-xs font-semibold text-text-muted uppercase tracking-widest mb-2 block">Password</label>
              <div className="relative">
                <Lock size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
                <input 
                  type="password" 
                  required
                  className="input-field pl-10"
                  placeholder="••••••••"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                />
              </div>
            </div>

            {error && (
              <div className="badge badge-danger w-full py-3 justify-center gap-2 text-xs">
                <AlertCircle size={14} /> {error}
              </div>
            )}

            <button 
              type="submit" 
              disabled={loading}
              className="btn-primary w-full py-4 flex items-center justify-center gap-2 group"
            >
              {loading ? <Loader2 size={18} className="animate-spin" /> : "Initiate Secure Session"}
              {!loading && <Shield size={16} className="group-hover:rotate-12 transition-transform" />}
            </button>

            <div className="relative py-4">
              <div className="absolute inset-0 flex items-center">
                <div className="w-full border-t border-border"></div>
              </div>
              <div className="relative flex justify-center text-[10px] uppercase tracking-widest">
                <span className="bg-[#09090B] px-4 text-text-muted">Or continue with</span>
              </div>
            </div>

            <button 
              type="button"
              onClick={async () => {
                setLoading(true);
                const { error } = await supabase.auth.signInWithOAuth({
                  provider: 'google',
                  options: {
                    redirectTo: window.location.origin
                  }
                });
                if (error) {
                  setError(error.message);
                  setLoading(false);
                }
              }}
              className="btn-ghost w-full py-4 flex items-center justify-center gap-3 border border-border hover:bg-surface-hover"
            >
              <img src="https://www.google.com/favicon.ico" className="w-4 h-4" alt="Google" />
              <span className="text-sm font-medium">Sign in with Google</span>
            </button>

            <div className="flex items-center justify-between mt-2">
              <button 
                type="button"
                onClick={async () => {
                  if (!email) {
                    setError("Please enter your admin email first");
                    return;
                  }
                  setLoading(true);
                  const { error } = await supabase.auth.resetPasswordForEmail(email, {
                    redirectTo: window.location.origin + '/reset-password'
                  });
                  setLoading(false);
                  if (error) setError(error.message);
                  else alert("Password reset link sent to your admin email.");
                }}
                className="text-[10px] uppercase tracking-widest text-text-muted hover:text-sage-green transition-colors"
              >
                Forgot Password?
              </button>
            </div>
          </form>
        </div>

        <p className="text-center text-[10px] text-text-muted uppercase tracking-[0.3em] opacity-40">
          System Node: SECURE-7 // {new Date().getFullYear()}
        </p>
      </div>
    </div>
  );
}
