import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { ScanEye, ShieldCheck, Trash2, Zap, FileSearch, RefreshCcw, ChevronLeft, Cpu, Activity, AlertCircle, CheckCircle2 } from "lucide-react";
import { Link } from "react-router-dom";

export default function SentinelNode() {
  const [flags, setFlags] = useState<any[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Simulated AI Scanning Logs (Can be connected to a 'moderation_logs' table if created)
    setTimeout(() => {
      setFlags([
        { id: 1, type: 'Market Listing', reason: 'Restricted Item Detection', score: 0.94, status: 'Flagged', time: 'Just now', subject: 'Electronics: iPhone 15' },
        { id: 2, type: 'Post Content', reason: 'Toxicity/Harassment', score: 0.88, status: 'Auto-Hidden', time: '12m ago', subject: 'General Thread' },
        { id: 3, type: 'User Profile', reason: 'Inappropriate Media', score: 0.72, status: 'Flagged', time: '1h ago', subject: 'New Registration' },
        { id: 4, type: 'Event', reason: 'Duplicate Entry', score: 0.99, status: 'Resolved', time: '3h ago', subject: 'Campus Concert' }
      ]);
      setIsLoading(false);
    }, 800);
  }, []);

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <Link to="/" className="text-xs text-text-muted hover:text-sage-green transition-colors flex items-center gap-1 mb-1">
            <ChevronLeft size={12} /> Dashboard
          </Link>
          <h1 className="text-2xl font-bold tracking-tight">AI Sentinel Node</h1>
          <p className="text-sm text-text-muted mt-1">Automated content moderation and threat detection</p>
        </div>
        <div className="flex items-center gap-4 bg-surface-elevated border border-border px-5 py-2.5 rounded-xl">
           <div className="flex items-center gap-2">
              <div className="w-2 h-2 bg-sage-green rounded-full animate-pulse"></div>
              <span className="text-[10px] font-bold uppercase tracking-widest text-text-muted">Active Monitoring</span>
           </div>
           <div className="h-4 w-px bg-border"></div>
           <span className="text-xs font-mono text-sage-green">v4.2.0-STABLE</span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        {/* System Stats */}
        <div className="lg:col-span-1 space-y-4">
           <div className="card p-5 space-y-4 bg-gradient-to-br from-sage-green/5 to-transparent">
              <h3 className="text-xs font-bold text-text-muted uppercase tracking-wider flex items-center gap-2">
                 <Cpu size={14} className="text-sage-green" /> Core Status
              </h3>
              <div className="space-y-3">
                 <div className="flex justify-between items-center text-xs">
                    <span className="text-text-muted">CPU Load</span>
                    <span className="font-mono">12%</span>
                 </div>
                 <div className="h-1 bg-border rounded-full overflow-hidden">
                    <div className="h-full bg-sage-green w-[12%]"></div>
                 </div>
                 <div className="flex justify-between items-center text-xs pt-1">
                    <span className="text-text-muted">Detection Latency</span>
                    <span className="font-mono">42ms</span>
                 </div>
                 <div className="flex justify-between items-center text-xs">
                    <span className="text-text-muted">Daily Scans</span>
                    <span className="font-mono">1,402</span>
                 </div>
              </div>
           </div>

           <div className="card p-5 space-y-4">
              <h3 className="text-xs font-bold text-text-muted uppercase tracking-wider flex items-center gap-2">
                 <Activity size={14} className="text-info" /> Accuracy Rate
              </h3>
              <div className="flex items-center gap-4">
                 <div className="text-3xl font-bold tracking-tight text-info">99.4%</div>
                 <p className="text-[10px] text-text-muted leading-tight">High confidence threshold active.</p>
              </div>
           </div>
        </div>

        {/* Action Logs */}
        <div className="lg:col-span-3 space-y-4">
          <div className="flex items-center justify-between px-2">
             <h3 className="text-sm font-semibold flex items-center gap-2">
                <ScanEye size={16} className="text-text-muted" /> Recent Sentinel Actions
             </h3>
             <button className="text-xs text-sage-green font-medium hover:underline flex items-center gap-1">
                <RefreshCcw size={12} /> Force Rescan
             </button>
          </div>

          <div className="space-y-3">
            {isLoading ? (
               <div className="card p-12 text-center text-text-muted text-xs">Synchronizing AI Node...</div>
            ) : (
              flags.map((flag) => (
                <div key={flag.id} className="card p-5 flex items-center gap-6 group hover:bg-surface-hover">
                  <div className={`w-12 h-12 rounded-xl flex items-center justify-center shrink-0 border ${
                    flag.status === 'Flagged' ? 'bg-danger/10 border-danger/20 text-danger' : 
                    flag.status === 'Auto-Hidden' ? 'bg-warning/10 border-warning/20 text-warning' : 
                    'bg-sage-green/10 border-sage-green/20 text-sage-green'
                  }`}>
                    <ScanEye size={20} />
                  </div>
                  
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 mb-1">
                       <span className="text-[10px] font-black uppercase tracking-widest text-text-muted">{flag.type}</span>
                       <span className="text-[10px] text-text-muted opacity-50">• {flag.time}</span>
                    </div>
                    <h4 className="text-sm font-bold truncate">{flag.reason}</h4>
                    <p className="text-xs text-text-muted truncate mt-0.5">Subject: {flag.subject}</p>
                  </div>

                  <div className="w-24 shrink-0 hidden sm:block">
                    <div className="flex justify-between text-[9px] font-black uppercase tracking-widest text-text-muted mb-1.5">
                       <span>Confidence</span>
                       <span>{Math.round(flag.score * 100)}%</span>
                    </div>
                    <div className="h-1 bg-border rounded-full overflow-hidden">
                       <div 
                         className={`h-full ${flag.score > 0.9 ? 'bg-danger' : 'bg-warning'}`} 
                         style={{ width: `${flag.score * 100}%` }}
                       ></div>
                    </div>
                  </div>

                  <div className="flex gap-2 shrink-0">
                    <button className="p-2 btn-ghost border border-border rounded-lg text-text-muted hover:text-sage-green">
                       <ShieldCheck size={18} />
                    </button>
                    <button className="p-2 btn-ghost border border-border rounded-lg text-text-muted hover:text-danger">
                       <Trash2 size={18} />
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>

          <div className="card p-8 border-dashed border-border/40 text-center">
             <FileSearch size={32} className="text-text-muted/20 mx-auto mb-3" />
             <p className="text-xs text-text-muted">No high-risk security threats currently active.</p>
          </div>
        </div>
      </div>
    </div>
  );
}
