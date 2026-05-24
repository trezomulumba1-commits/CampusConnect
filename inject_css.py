import re

css_path = 'campus-connect-landing/style.css'
html_path = 'campus-connect-landing/index.html'

with open(css_path, 'r', encoding='utf-8') as f:
    css = f.read()

new_css = '''
/* =========================================================
   CINEMATIC DEMO OVERHAUL
   ========================================================= */

/* Cinematic Splash */
.cinematic-splash {
    position: absolute; top:0; left:0; right:0; bottom:0;
    background: #000; z-index: 300; display: flex; align-items: center; justify-content: center;
    transition: opacity 0.8s cubic-bezier(0.25, 1, 0.5, 1);
    overflow: hidden; pointer-events: none;
}
.cinematic-splash.active { opacity: 1; pointer-events: all; }
.cinematic-splash.hidden { opacity: 0; pointer-events: none; }

.ambient-glow {
    position: absolute; width: 150%; height: 150%;
    background: radial-gradient(circle at center, rgba(132, 169, 140, 0.15) 0%, transparent 60%);
    animation: breatheGlow 4s ease-in-out infinite alternate;
}
@keyframes breatheGlow {
    0% { transform: scale(0.9); opacity: 0.8; }
    100% { transform: scale(1.1); opacity: 1; }
}
.splash-logo-container {
    position: relative; z-index: 2; color: #fff; transform: scale(1);
    animation: startupPop 1.2s cubic-bezier(0.16, 1, 0.3, 1) forwards;
}
@keyframes startupPop {
    0% { transform: scale(0.8); opacity: 0; filter: blur(10px); }
    100% { transform: scale(1); opacity: 1; filter: blur(0); }
}

/* Login Sheet */
.login-sheet {
    z-index: 310; height: 65%; background: var(--compose-black);
    padding: 32px 24px; border-top: 1px solid rgba(255,255,255,0.05);
    box-shadow: 0 -20px 40px rgba(0,0,0,0.5);
    display: flex; flex-direction: column; justify-content: flex-start;
}
.login-sheet-handle {
    width: 40px; height: 4px; background: rgba(255,255,255,0.2);
    border-radius: 2px; margin: 0 auto 24px auto;
}
.login-sheet h2 { font-size: 24px; font-weight: 900; margin-bottom: 4px; color: #fff; }
.login-subtitle { font-size: 13px; color: var(--text-secondary); margin-bottom: 32px; }

.form-group { margin-bottom: 20px; }
.form-group label { display: block; font-size: 11px; font-weight: 700; color: var(--text-secondary); margin-bottom: 8px; text-transform: uppercase; letter-spacing: 0.5px; }
.fake-input { 
    background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.08);
    border-radius: 12px; padding: 16px; font-size: 14px; color: #fff;
    font-family: monospace; display: flex; align-items: center;
}
.login-btn {
    margin-top: auto; padding: 16px; border-radius: 16px; font-size: 15px; font-weight: 800;
    display: flex; justify-content: center; align-items: center;
}

/* Ghost Preview Overlay */
.ghost-preview-overlay {
    position: absolute; top:0; left:0; right:0; bottom:0;
    background: rgba(0,0,0,0.95); z-index: 400; backdrop-filter: blur(10px);
    display: flex; align-items: center; justify-content: center; padding: 24px;
    opacity: 0; pointer-events: none; transition: opacity 0.2s;
}
.ghost-preview-overlay.active { opacity: 1; pointer-events: all; }
.ghost-card {
    background: #000; border: 1px solid rgba(255,255,255,0.1); border-radius: 20px;
    padding: 24px; color: #fff; width: 100%; transform: scale(0.95); transition: transform 0.2s cubic-bezier(0.25, 1, 0.5, 1);
    box-shadow: 0 20px 50px rgba(0,0,0,0.8);
}
.ghost-preview-overlay.active .ghost-card { transform: scale(1); }

/* Navigation Z-Index Fix */
.glass-nav-container {
    z-index: 100 !important;
    background: rgba(20, 20, 22, 0.95) !important;
    backdrop-filter: blur(20px) saturate(180%) !important;
    border-top: 1px solid rgba(255,255,255,0.05) !important;
}

/* Feed Container Bottom Padding Fix */
.feed-scroll-container, .market-grid, .chat-list, .spaces-list-container {
    padding-bottom: 120px !important;
    -webkit-overflow-scrolling: touch;
}

/* Apple-style Product Detail */
.apple-spec-sheet {
    background: var(--compose-black); color: #fff;
}
.spec-hero-img {
    width: 100%; height: 300px; object-fit: cover; border-radius: 0 0 24px 24px;
}
.spec-content { padding: 24px; }
.spec-title { font-size: 24px; font-weight: 900; margin-bottom: 8px; }
.spec-price { font-size: 20px; color: var(--compose-sage); font-weight: 800; margin-bottom: 16px; }
.spec-seller-card {
    display: flex; align-items: center; gap: 12px; padding: 16px; 
    background: rgba(255,255,255,0.03); border-radius: 16px; margin-bottom: 24px;
    border: 1px solid rgba(255,255,255,0.05);
}
.action-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.btn-whatsapp { background: #25D366; color: #fff; border: none; }
.btn-call { background: rgba(255,255,255,0.1); color: #fff; border: none; }

/* Enhanced Chat UI */
.chat-timestamp { font-size: 9px; opacity: 0.5; margin-top: 4px; text-align: right; }
.chat-bubble.outgoing .chat-timestamp { color: rgba(255,255,255,0.8); }
.chat-row-meta { display: flex; flex-direction: column; align-items: flex-end; justify-content: center; gap: 4px;}
.chat-time { font-size: 10px; color: var(--text-secondary); }
.unread-badge { background: var(--brand-accent); color: #fff; font-size: 9px; font-weight: 800; padding: 2px 6px; border-radius: 10px; }
.online-dot { width: 10px; height: 10px; background: #25D366; border-radius: 50%; position: absolute; bottom: 0; right: 0; border: 2px solid var(--compose-black); }
.avatar-wrapper { position: relative; width: 48px; height: 48px; }
.chat-row { padding: 12px 16px; transition: background 0.2s; }
.chat-row:active { background: rgba(255,255,255,0.05); }

/* Remove Demo Create Buttons */
.demo-fab { display: none !important; }
'''

if 'CINEMATIC DEMO OVERHAUL' not in css:
    with open(css_path, 'a', encoding='utf-8') as f:
        f.write(new_css)
        print('Injected CSS')

