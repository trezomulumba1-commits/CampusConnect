import { useEffect, useState } from "react";
import { supabase } from "../lib/supabase";
import { ShieldAlert, MapPin, CheckCircle2, ChevronLeft, Phone, Clock, AlertTriangle, Navigation, User } from "lucide-react";
import { Link } from "react-router-dom";

export default function SecurityNode() {
  const [alerts, setAlerts] = useState<any[]>([]);
  const [selectedAlert, setSelectedAlert] = useState<any | null>(null);

  useEffect(() => {
    async function fetchAlerts() {
      const { data } = await supabase
        .from('security_alerts')
        .select('*, profiles(full_name, phone_number, student_number)')
        .order('created_at', { ascending: false });
      if (data) {
        setAlerts(data);
        if (data.length > 0) setSelectedAlert(data[0]);
      }
    }
    fetchAlerts();

    const sub = supabase.channel('security_alerts').on('postgres_changes', { event: 'INSERT', table: 'security_alerts' }, p => {
      // For real-time updates
      fetchAlerts();
    }).subscribe();

    return () => { supabase.removeChannel(sub); };
  }, []);

  const resolveAlert = async (id: string) => {
    const { error } = await supabase
      .from('security_alerts')
      .update({ status: 'resolved' })
      .eq('id', id);
    if (!error) {
      setAlerts(alerts.map(a => a.id === id ? { ...a, status: 'resolved' } : a));
    }
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <Link to="/" className="text-xs text-text-muted hover:text-danger transition-colors flex items-center gap-1 mb-1">
            <ChevronLeft size={12} /> Dashboard
          </Link>
          <h1 className="text-2xl font-bold tracking-tight">Security Command Center</h1>
          <p className="text-sm text-text-muted mt-1">Real-time SOS monitoring and emergency dispatch</p>
        </div>
        <div className="flex gap-3">
          <div className="badge badge-danger animate-pulse">
            <ShieldAlert size={12} />
            {alerts.filter(a => a.status === 'Active').length} Active SOS
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Alert List */}
        <div className="lg:col-span-1 card p-0">
          <div className="p-4 border-b border-border bg-danger/5">
            <h3 className="text-sm font-bold text-danger flex items-center gap-2">
              <AlertTriangle size={16} /> Live Alert Feed
            </h3>
          </div>
          <div className="divide-y divide-border h-[600px] overflow-y-auto">
            {alerts.length === 0 ? (
              <div className="p-12 text-center">
                <CheckCircle2 size={40} className="mx-auto text-sage-green mb-3 opacity-20" />
                <p className="text-xs text-text-muted">Perimeter Secure</p>
              </div>
            ) : (
              alerts.map((alert) => (
                <div 
                  key={alert.id} 
                  onClick={() => setSelectedAlert(alert)}
                  className={`p-4 cursor-pointer transition-all border-l-4 ${
                    selectedAlert?.id === alert.id ? 'bg-danger/5 border-danger' : 'border-transparent hover:bg-surface-hover'
                  }`}
                >
                  <div className="flex justify-between items-start mb-2">
                    <span className={`badge text-[9px] ${alert.status === 'Active' ? 'badge-danger animate-pulse' : 'badge-success'}`}>
                      {alert.status === 'Active' ? 'URGENT SOS' : 'RESOLVED'}
                    </span>
                    <span className="text-[10px] text-text-muted font-medium">{new Date(alert.created_at).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
                  </div>
                  <h4 className="text-sm font-bold truncate">{alert.profiles?.full_name || 'Anonymous Student'}</h4>
                  <p className="text-xs text-text-muted mt-1 flex items-center gap-1">
                    <MapPin size={10} /> {alert.latitude.toFixed(4)}, {alert.longitude.toFixed(4)}
                  </p>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Detailed View / Tactical View */}
        <div className="lg:col-span-2 space-y-6">
          {selectedAlert ? (
            <div className={`card p-6 border-2 ${selectedAlert.status === 'Active' ? 'border-danger/40 shadow-[0_0_30px_rgba(239,68,68,0.1)]' : 'border-border'}`}>
              <div className="flex justify-between items-start mb-8">
                <div className="flex items-center gap-5">
                   <div className={`w-16 h-16 rounded-2xl flex items-center justify-center ${selectedAlert.status === 'Active' ? 'bg-danger/10 text-danger' : 'bg-sage-green/10 text-sage-green'}`}>
                     <ShieldAlert size={32} />
                   </div>
                   <div>
                     <h2 className="text-xl font-bold tracking-tight">{selectedAlert.profiles?.full_name || 'Emergency Subject'}</h2>
                     <p className="text-sm text-text-muted">{selectedAlert.profiles?.student_number || 'ID Unknown'}</p>
                   </div>
                </div>
                <div className="text-right">
                   <p className="text-[10px] text-text-muted uppercase font-black tracking-widest mb-1">Time Elapsed</p>
                   <p className="text-lg font-mono font-bold text-danger">
                     {new Date(selectedAlert.created_at).toLocaleDateString()}
                   </p>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
                <div className="card-flat p-5 space-y-4">
                   <h3 className="text-xs font-bold text-text-muted uppercase tracking-wider flex items-center gap-2">
                     <MapPin size={14} className="text-danger" /> Precise Location
                   </h3>
                   <div className="space-y-2">
                      <div className="flex justify-between text-sm">
                        <span className="text-text-muted">Latitude</span>
                        <span className="font-mono font-bold">{selectedAlert.latitude}</span>
                      </div>
                      <div className="flex justify-between text-sm">
                        <span className="text-text-muted">Longitude</span>
                        <span className="font-mono font-bold">{selectedAlert.longitude}</span>
                      </div>
                   </div>
                   <a 
                    href={`https://www.google.com/maps?q=${selectedAlert.latitude},${selectedAlert.longitude}`} 
                    target="_blank" 
                    rel="noopener"
                    className="btn-primary w-full text-xs flex items-center justify-center gap-2 mt-4"
                   >
                     <Navigation size={14} /> Open Tactical Map
                   </a>
                </div>

                <div className="card-flat p-5 space-y-4">
                   <h3 className="text-xs font-bold text-text-muted uppercase tracking-wider flex items-center gap-2">
                     <Phone size={14} className="text-sage-green" /> Contact Payload
                   </h3>
                   <div className="space-y-2">
                      <div className="flex justify-between text-sm">
                        <span className="text-text-muted">Phone</span>
                        <span className="font-bold">{selectedAlert.profiles?.phone_number || 'No Phone Linked'}</span>
                      </div>
                      <div className="flex justify-between text-sm">
                        <span className="text-text-muted">Status</span>
                        <span className={`font-bold ${selectedAlert.status === 'Active' ? 'text-danger' : 'text-sage-green'}`}>{selectedAlert.status}</span>
                      </div>
                   </div>
                   <button className="btn-ghost w-full text-xs flex items-center justify-center gap-2 border border-border mt-4">
                     <Clock size={14} /> View Alert History
                   </button>
                </div>
              </div>

              <div className="flex gap-4">
                {selectedAlert.status === 'Active' && (
                  <button 
                    onClick={() => resolveAlert(selectedAlert.id)}
                    className="flex-1 btn-primary bg-sage-green hover:bg-sage-light text-black flex items-center justify-center gap-2 py-4"
                  >
                    <CheckCircle2 size={18} /> Mark as Resolved & Secure
                  </button>
                )}
                <button className="btn-danger flex-1 flex items-center justify-center gap-2 py-4">
                  <ShieldAlert size={18} /> Deploy On-Site Security
                </button>
              </div>
            </div>
          ) : (
            <div className="card p-24 text-center">
              <ShieldAlert size={48} className="mx-auto text-text-muted/20 mb-4" />
              <p className="text-sm text-text-muted">Select an active SOS alert to monitor</p>
            </div>
          )}

          {/* Map Mockup Area */}
          <div className="card-flat h-48 bg-surface-elevated flex items-center justify-center relative overflow-hidden border-dashed border-border/40">
             <div className="absolute inset-0 opacity-5" style={{backgroundImage: 'radial-gradient(circle, #fff 1px, transparent 1px)', backgroundSize: '20px 20px'}}></div>
             <div className="text-center relative z-10">
                <Navigation size={24} className="text-text-muted/30 mx-auto mb-2 animate-pulse" />
                <p className="text-[10px] font-bold text-text-muted uppercase tracking-[0.2em]">Map Visualizer Standby</p>
             </div>
          </div>
        </div>
      </div>
    </div>
  );
}
