
import { useState } from "react";
import { supabase } from "../lib/supabase";
import { Shield, Lock, AlertCircle, Loader2, CheckCircle2 } from "lucide-react";
import { useNavigate } from "react-router-dom";

export default function ResetPasswordPage() {
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const navigate = useNavigate();

  const handleReset = async (e: React.FormEvent) => {
    e.preventDefault();
    if (password !== confirmPassword) {
      setError("Passwords do not match");
      return;
    }
    if (password.length < 6) {
      setError("Password must be at least 6 characters");
      return;
    }

    setLoading(true);
    setError(null);

    const { error: resetError } = await supabase.auth.updateUser({
      password: password
    });

    setLoading(false);
    if (resetError) {
      setError(resetError.message);
    } else {
      setSuccess(true);
      setTimeout(() => {
        navigate("/");
      }, 3000);
    }
  };

  return (
    <div className="min-h-screen bg-[#09090B] flex items-center justify-center p-6 font-sans">
      <div className="max-w-md w-full space-y-8 animate-page">
        <div className="text-center">
          <div className="w-16 h-16 bg-sage-green rounded-2xl flex items-center justify-center mx-auto mb-6 shadow-[0_0_40px_rgba(132,169,140,0.2)]">
            <Lock size={32} className="text-[#09090B]" />
          </div>
          <h1 className="text-3xl font-bold tracking-tight text-text-primary">Update Password</h1>
          <p className="text-text-muted mt-2">Secure your administrative access</p>
        </div>

        <div className="card p-8 shadow-2xl">
          {success ? (
            <div className="text-center space-y-4">
              <div className="flex justify-center">
                <CheckCircle2 size={48} className="text-sage-green" />
              </div>
              <h2 className="text-xl font-bold text-text-primary">Password Updated!</h2>
              <p className="text-sm text-text-muted">Your password has been changed successfully. Redirecting you to login...</p>
            </div>
          ) : (
            <form onSubmit={handleReset} className="space-y-6">
              <div>
                <label className="text-xs font-semibold text-text-muted uppercase tracking-widest mb-2 block">New Password</label>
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

              <div>
                <label className="text-xs font-semibold text-text-muted uppercase tracking-widest mb-2 block">Confirm Password</label>
                <div className="relative">
                  <Lock size={16} className="absolute left-3.5 top-1/2 -translate-y-1/2 text-text-muted" />
                  <input 
                    type="password" 
                    required
                    className="input-field pl-10"
                    placeholder="••••••••"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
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
                {loading ? <Loader2 size={18} className="animate-spin" /> : "Update Admin Password"}
                {!loading && <Shield size={16} className="group-hover:rotate-12 transition-transform" />}
              </button>
            </form>
          )}
        </div>

        <p className="text-center text-[10px] text-text-muted uppercase tracking-[0.3em] opacity-40">
          System Node: SECURE-7 // {new Date().getFullYear()}
        </p>
      </div>
    </div>
  );
}
