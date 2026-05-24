import re

with open('campus-connect-landing/index.html', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add cinematic.css to head
if 'cinematic.css' not in content:
    content = content.replace('<link rel=\"stylesheet\" href=\"style.css\">', '<link rel=\"stylesheet\" href=\"style.css\">\n    <link rel=\"stylesheet\" href=\"cinematic.css\">')

# 2. Replace the mock-login-screen with cinematic splash and login sheet
old_login = '''<!-- =======================================================
                             MOCK LOGIN SCREEN (Demo Entrypoint)
                             ======================================================= -->
                        <div class="mock-login-screen" id="mock-login-screen">'''

# We need to find where mock-login-screen ends. It's before <!-- End Screen Container -->
pattern = re.compile(r'<!-- \s*MOCK LOGIN SCREEN[\s\S]*?</div>\s*</div>\s*</div>\s*<!-- End Screen Container -->', re.MULTILINE)

new_login = '''<!-- =======================================================
                             CINEMATIC SPLASH & LOGIN (Demo Entrypoint)
                             ======================================================= -->
                        
                        <!-- Cinematic Splash -->
                        <div id="cinematic-splash" class="cinematic-splash active">
                            <div class="splash-glow"></div>
                            <div class="splash-streak" style="left: 20%; animation-delay: 0s;"></div>
                            <div class="splash-streak" style="left: 80%; animation-delay: 1.5s;"></div>
                            <div class="splash-logo">
                                <svg viewBox="55 45 155 155" width="64" height="64" xmlns="http://www.w3.org/2000/svg">
                                    <path d="M 121.500 48.698 C 113.781 49.721, 96 56.239, 96 58.045 C 96 59.921, 105.016 67.786, 110.289 70.510 L 116.079 73.500 118.018 71 C 121.346 66.710, 126.797 55.673, 127.526 51.750 C 128.283 47.674, 128.478 47.772, 121.500 48.698 M 133.465 50.750 C 132.421 55.760, 127.866 66.409, 124.864 70.857 C 123.237 73.267, 122.040 75.344, 122.203 75.472 C 122.983 76.084, 132.169 78, 134.321 78 C 136.601 78, 136.836 77.476, 138.030 69.750 C 138.730 65.213, 140.094 58.720, 141.061 55.322 C 143.011 48.465, 142.749 48, 136.937 48 C 134.580 48, 133.931 48.514, 133.465 50.750 M 146.554 55.250 C 145.385 59.336, 142 76.714, 142 78.631 C 142 78.834, 144.436 79, 147.413 79 L 152.825 79 155.510 71.974 C 157.878 65.777, 160.955 55.615, 160.988 53.882 C 160.999 53.339, 150.438 50, 148.712 50 C 148.351 50, 147.380 52.362, 146.554 55.250 M 163.252 66.282 C 161.465 71.812, 160.242 76.576, 160.534 76.867 C 161.540 77.873, 178.352 72.465, 182 69.961 C 183.725 68.778, 177.101 62.226, 170.275 58.364 L 166.500 56.228 163.252 66.282 M 85.131 65.085 C 78.927 70.024, 78.934 69.053, 85.055 75.751 C 87.836 78.793, 91.330 83.694, 92.821 86.643 L 95.532 92.003 99.516 89.368 C 103.560 86.693, 112.002 79.032, 111.998 78.042 C 111.996 77.744, 109.511 76.202, 106.475 74.616 C 103.439 73.029, 98.748 69.317, 96.051 66.366 C 90.202 59.966, 91.386 60.104, 85.131 65.085 M 178.569 77.024 C 173.658 79.131, 166.758 81.427, 163.236 82.127 L 156.833 83.400 151.417 94.255 C 148.437 100.226, 146 105.341, 146 105.623 C 146 106.895, 173.338 96.792, 186.203 90.765 L 196.906 85.751 192.958 79.938 C 187.847 72.412, 188.850 72.615, 178.569 77.024 M 73.786 77.071 C 69.668 82.526, 65.477 90.108, 63.166 96.287 L 61.028 102 64.804 102 C 69.331 102, 78.539 99.742, 85.747 96.865 L 90.995 94.770 87.945 89.048 C 86.268 85.901, 82.978 81.147, 80.635 78.484 L 76.374 73.643 73.786 77.071 M 113.755 84.732 C 111.166 87.354, 106.450 91.258, 103.274 93.408 L 97.500 97.315 97.500 106.654 C 97.500 114.288, 97.774 115.993, 99 115.993 C 101.801 115.994, 118.463 112.980, 127.121 110.905 L 135.743 108.840 135.621 96.380 C 135.508 84.775, 135.363 83.892, 133.500 83.506 C 132.400 83.279, 129.249 82.650, 126.498 82.110 C 123.747 81.569, 120.813 80.865, 119.978 80.545 C 119.011 80.174, 116.755 81.691, 113.755 84.732 M 193.494 93.035 C 187.436 96.610, 161.438 107.011, 150.750 110.135 C 146.488 111.381, 143 112.904, 143 113.519 C 143 118.269, 149.079 132.351, 154.730 140.691 L 157.570 144.882 160.966 139.905 C 168.544 128.799, 185.832 114.512, 198.092 109.222 C 204.849 106.306, 205.005 105.815, 201.877 97.288 C 199.049 89.582, 199.207 89.662, 193.494 93.035 M 85.868 102.711 C 82.770 103.947, 75.570 105.781, 69.868 106.787 L 59.500 108.615 58.829 114.054 C 58.460 117.045, 58.333 119.666, 58.546 119.879 C 58.882 120.216, 66.791 119.526, 86.619 117.430 L 91.738 116.889 92.321 111.694 C 92.642 108.837, 92.589 105.142, 92.202 103.481 L 91.500 100.463 85.868 102.711 M 198.449 114.827 C 183.933 122.471, 168.468 136.068, 163.357 145.679 L 161.500 149.172 167.046 154.352 C 172.553 159.497, 184.566 168.512, 187.324 169.571 C 188.291 169.942, 190.251 167.885, 193.288 163.312 C 202.582 149.317, 206.273 136.772, 205.792 120.807 L 205.500 111.114 198.449 114.827 M 129 116.076 C 127.075 116.555, 119.013 118.068, 111.085 119.439 C 103.157 120.809, 96.370 122.283, 96.003 122.715 C 95.136 123.735, 90.901 134.246, 91.240 134.534 C 91.383 134.655, 93.525 135.760, 96 136.990 C 98.475 138.219, 102.938 141.046, 105.917 143.271 L 111.335 147.318 113.683 144.409 C 118.043 139.007, 134.118 114.999, 133.306 115.102 C 132.863 115.159, 130.925 115.597, 129 116.076 M 133 126.367 C 129.975 130.819, 124.731 138.221, 121.347 142.816 L 115.195 151.169 120.207 157.835 C 122.964 161.501, 126.394 166.873, 127.829 169.773 C 129.448 173.043, 130.930 174.857, 131.732 174.549 C 132.443 174.276, 135.880 173.761, 139.369 173.403 L 145.713 172.753 147.474 167.127 C 148.442 164.032, 150.466 158.771, 151.971 155.435 L 154.707 149.370 152.321 146.435 C 148.315 141.507, 143.680 132.870, 141.024 125.386 L 138.500 118.271 133 126.367 M 73.750 123.836 L 59 125.366 59 128.593 L 59 131.819 67.750 131.670 C 72.563 131.588, 78.574 131.872, 81.110 132.301 L 85.719 133.080 87.860 128.105 C 90.199 122.666, 90.373 121.924, 89.250 122.153 C 88.838 122.237, 81.862 122.994, 73.750 123.836 M 60.011 137.659 C 60.055 141.070, 66.737 158, 68.039 158 C 69.956 158, 82.707 139.375, 81.571 138.235 C 80.530 137.191, 59.998 136.642, 60.011 137.659 M 84.450 145.509 C 82.408 148.585, 78.584 153.874, 75.951 157.262 L 71.164 163.422 73.325 166.461 C 74.513 168.132, 77.618 171.715, 80.224 174.422 C 85.935 180.352, 84.736 181.048, 98.833 163.631 L 108.440 151.763 105.470 149.349 C 101.885 146.435, 93.328 141.473, 90.331 140.570 C 88.514 140.023, 87.560 140.824, 84.450 145.509 M 156.202 158.793 C 155.098 161.382, 153.513 165.819, 152.679 168.654 L 151.165 173.808 154.559 174.445 C 156.425 174.795, 161.443 176.836, 165.708 178.979 L 173.463 182.877 176.499 181.001 C 178.168 179.969, 180.536 178.058, 181.761 176.755 L 183.987 174.385 177.914 170.102 C 174.574 167.746, 168.774 163.179, 165.025 159.953 L 158.209 154.086 156.202 158.793 M 106.248 162.750 C 103.419 166.463, 98.639 172.406, 95.626 175.958 L 90.147 182.415 93.621 184.776 C 101.454 190.099, 102.874 190.220, 107.948 185.997 C 110.451 183.913, 115.337 180.792, 118.805 179.062 L 125.111 175.915 122.932 172.208 C 119.121 165.722, 112.536 156, 111.954 156 C 111.645 156, 109.077 159.037, 106.248 162.750 M 139 178.656 C 137.625 178.878, 135.554 179.263, 134.398 179.512 L 132.296 179.964 134.551 187.732 L 136.805 195.500 140.153 195.157 C 144.306 194.732, 143.816 195.811, 144.089 186.489 C 144.339 177.947, 144.249 177.808, 139 178.656 M 149.449 184.565 C 148.181 194.707, 150.804 195.347, 164.500 188.240 L 168.500 186.164 162 183.184 C 150.684 177.996, 150.264 178.043, 149.449 184.565 M 120.125 184.481 C 111.280 189.247, 109.360 191.059, 111.496 192.621 C 113.366 193.988, 129.702 196.631, 130.618 195.715 C 131.135 195.199, 127.357 180.957, 126.721 181.023 C 126.600 181.035, 123.631 182.591, 120.125 184.481" fill="currentColor" fill-rule="evenodd"/>
                                </svg>
                                <div class="splash-title">campus<span>connect</span></div>
                            </div>
                        </div>

                        <!-- Login Sheet -->
                        <div id="demo-login-sheet" class="login-sheet">
                            <div class="login-handle"></div>
                            <div class="login-head">
                                <h2>campus<span>connect</span></h2>
                                <p>Enterprise Security Demo</p>
                            </div>
                            
                            <div class="login-field">
                                <label>Institutional Email</label>
                                <div class="login-field-input">student@unilus.ac.zm</div>
                            </div>
                            <div class="login-field">
                                <label>Password</label>
                                <div class="login-field-input">••••••••••••</div>
                            </div>
                            
                            <button id="cinematic-login-btn" class="demo-cta ripple" onclick="executeCinematicLogin()">
                                Continue in Demo Mode
                            </button>
                        </div>
                        
                        <!-- Ghost Preview Overlay -->
                        <div id="ghost-preview-overlay" class="ghost-overlay" onclick="closeGhostPreview()">
                            <div class="ghost-card" id="ghost-card">
                                <h4 id="ghost-title">Title</h4>
                                <p id="ghost-desc">Description</p>
                            </div>
                        </div>

                    </div> <!-- End Screen Container -->'''

content = pattern.sub(new_login, content)

# 3. Add Javascript Logic for Cinematic interactions
# We will replace the entire script section to avoid duplicate vars
js_start_idx = content.find('<script>')
if js_start_idx != -1:
    new_script = '''<script>
        // Cinematic Login Sequence
        window.addEventListener('load', () => {
            // Wait 0.6s then slide up login sheet
            setTimeout(() => {
                document.getElementById('demo-login-sheet').classList.add('active');
            }, 600);
        });

        function executeCinematicLogin() {
            triggerSensory('success');
            const btn = document.getElementById('cinematic-login-btn');
            btn.classList.add('loading');
            btn.textContent = 'Authenticating...';
            
            setTimeout(() => {
                document.getElementById('demo-login-sheet').classList.remove('active');
                document.getElementById('cinematic-splash').classList.remove('active');
                showToast('Signed in securely.');
                // By default, home screen is active in html, but let's make sure
            }, 800);
        }

        // Ghost Preview
        let previewTimer;
        document.querySelectorAll('.feed-card, .market-card').forEach(card => {
            // Touch events for mobile long press
            card.addEventListener('touchstart', (e) => {
                previewTimer = setTimeout(() => {
                    openGhostPreview(card);
                    triggerSensory('tap'); // haptic feedback
                }, 500); // 500ms long press
            });
            card.addEventListener('touchend', () => clearTimeout(previewTimer));
            card.addEventListener('touchmove', () => clearTimeout(previewTimer));
            
            // Mouse events for desktop testing
            card.addEventListener('mousedown', (e) => {
                if(e.button !== 0) return;
                previewTimer = setTimeout(() => {
                    openGhostPreview(card);
                    triggerSensory('tap');
                }, 500);
            });
            card.addEventListener('mouseup', () => clearTimeout(previewTimer));
            card.addEventListener('mouseleave', () => clearTimeout(previewTimer));
            card.addEventListener('contextmenu', (e) => { e.preventDefault(); openGhostPreview(card); triggerSensory('tap'); });
        });

        function openGhostPreview(card) {
            const overlay = document.getElementById('ghost-preview-overlay');
            const titleEl = document.getElementById('ghost-title');
            const descEl = document.getElementById('ghost-desc');
            
            let title = '', desc = '';
            if (card.classList.contains('feed-card')) {
                title = card.querySelector('.feed-meta h4').textContent;
                desc = card.querySelector('.feed-body').textContent;
            } else if (card.classList.contains('market-card')) {
                title = card.querySelector('.market-title').textContent;
                desc = card.querySelector('.market-price').textContent;
            }
            
            titleEl.textContent = title;
            descEl.textContent = desc;
            overlay.classList.add('active');
            if (navigator.vibrate) navigator.vibrate([15, 30, 15]);
        }
        function closeGhostPreview() {
            document.getElementById('ghost-preview-overlay').classList.remove('active');
        }

        // --- Keep other necessary functions ---
        function toggleTheme() { document.body.classList.toggle('light-mode'); }
        function updateTime() {
            const timeSpan = document.getElementById('phone-time');
            if(!timeSpan) return;
            const now = new Date();
            const hrs = String(now.getHours()).padStart(2, '0');
            const mins = String(now.getMinutes()).padStart(2, '0');
            timeSpan.textContent = hrs + ':' + mins;
        }
        setInterval(updateTime, 1000); updateTime();

        function enterFullscreenDemo() {
            document.querySelector('.phone-frame-container').classList.add('fullscreen-mode');
            document.body.style.overflow = 'hidden';
            document.querySelector('.phone-notch').classList.add('demo-hide-camera');
            if (window.incrementDemoClicks) incrementDemoClicks();
        }

        function exitFullscreenDemo() {
            document.querySelector('.phone-frame-container').classList.remove('fullscreen-mode');
            document.body.style.overflow = '';
            document.querySelector('.phone-notch').classList.remove('demo-hide-camera');
        }

        function switchPhoneScreen(screenName, element) {
            document.querySelectorAll('.sub-screen').forEach(s => s.classList.remove('open'));
            const screens = document.querySelectorAll('.app-screen');
            screens.forEach(s => s.classList.remove('active'));
            const targetScreen = document.getElementById('screen-' + screenName);
            if (targetScreen) targetScreen.classList.add('active');

            const navItems = document.querySelectorAll('.nav-item');
            navItems.forEach(n => {
                n.classList.remove('active');
                const icon = n.querySelector('.nav-icon');
                if (icon) icon.classList.remove('filled');
            });
            
            if (element) {
                element.classList.add('active');
                const elIcon = element.querySelector('.nav-icon');
                if (elIcon) elIcon.classList.add('filled');
            }
        }

        // Sensory
        let audioCtx = null;
        function playBeep(freq, type, duration) {
            try {
                if (!audioCtx) audioCtx = new (window.AudioContext || window.webkitAudioContext)();
                if (audioCtx.state === 'suspended') audioCtx.resume();
                const osc = audioCtx.createOscillator();
                const gain = audioCtx.createGain();
                osc.type = type || 'sine';
                osc.frequency.setValueAtTime(freq || 440, audioCtx.currentTime);
                gain.gain.setValueAtTime(0.08, audioCtx.currentTime);
                gain.gain.exponentialRampToValueAtTime(0.0001, audioCtx.currentTime + duration);
                osc.connect(gain);
                gain.connect(audioCtx.destination);
                osc.start();
                osc.stop(audioCtx.currentTime + duration);
            } catch(e) {}
        }

        function triggerSensory(actionType) {
            try {
                if (navigator.vibrate) {
                    if (actionType === 'tap') navigator.vibrate(12);
                    else if (actionType === 'success') navigator.vibrate([15, 30, 15]);
                }
                if (actionType === 'tap') playBeep(650, 'sine', 0.08);
                else if (actionType === 'success') {
                    playBeep(587.33, 'triangle', 0.08);
                    setTimeout(() => playBeep(880.00, 'triangle', 0.15), 70);
                }
            } catch (err) {}
        }
        
        function showToast(message) {
            let toast = document.getElementById('demo-toast');
            if(!toast) {
                toast = document.createElement('div');
                toast.id = 'demo-toast';
                toast.className = 'demo-toast';
                document.querySelector('.phone-inner').appendChild(toast);
            }
            toast.textContent = message;
            toast.classList.add('show');
            setTimeout(() => toast.classList.remove('show'), 2500);
        }

        // ==========================================
        // Chat Ecosystem Logic
        // ==========================================
        let conversations = {
            'Muna Musonda': [
                { sender: 'them', text: 'Did you finish the database schema for the project?', time: '10:42 AM' },
                { sender: 'me', text: 'Almost done. Just fixing the foreign key constraints.', time: '10:45 AM' },
                { sender: 'them', text: 'Okay cool. Let me know when you push to GitHub.', time: '10:46 AM' }
            ],
            'Dr. Phiri': [
                { sender: 'them', text: 'Your assignment submission was missing the cover page. Please resubmit by 17:00.', time: 'Yesterday' }
            ],
            'Student Council Hub': [
                { sender: 'them', text: 'Reminder: The townhall meeting is at 14:00 in the main auditorium. Attendance is mandatory for all class reps.', time: '08:00 AM' }
            ],
            'ICT Help Desk': [
                { sender: 'me', text: 'My student portal password reset is failing.', time: 'Tuesday' },
                { sender: 'them', text: 'We have reset it manually. Your temporary password is: UNILUS2026. Please change it upon login.', time: 'Tuesday' }
            ],
            'UNILUS Events': [
                { sender: 'them', text: 'Cultural Night tickets are almost sold out! Grab yours at the main entrance.', time: '11:00 AM' }
            ],
            'Mercy Banda': [
                { sender: 'them', text: 'Are you attending the entrepreneurship seminar?', time: '14:20 PM' }
            ]
        };

        let mockReplies = {
            'Muna Musonda': ["Got it. Send the link when ready.", "Are we meeting tomorrow?", "Nice."],
            'Dr. Phiri': ["Received. Thank you.", "Make sure it follows APA format."],
            'Student Council Hub': ["Noted.", "Please ensure your constituents are informed."],
            'ICT Help Desk': ["Is there anything else we can help with?", "Ticket closed."],
            'UNILUS Events': ["See you there!", "Don't forget your student ID."],
            'Mercy Banda': ["Great, let's sit together.", "Okay!"]
        };

        let currentChatPartner = '';

        function openChatDetail(partner) {
            triggerSensory('tap');
            currentChatPartner = partner;
            document.getElementById('chat-detail-name').textContent = partner;
            
            const container = document.getElementById('chat-bubbles-list');
            container.innerHTML = '';
            
            const msgs = conversations[partner] || [];
            msgs.forEach(m => {
                const b = document.createElement('div');
                b.className = m.sender === 'me' ? 'chat-bubble outgoing chat-bubble-animate' : 'chat-bubble incoming chat-bubble-animate';
                b.innerHTML = m.text + <div class="bubble-time"></div>;
                if(m.sender === 'me') b.innerHTML += <div class="delivered-status">Delivered</div>;
                container.appendChild(b);
            });
            
            document.getElementById('subscreen-chat-detail').classList.add('open');
            setTimeout(() => { container.scrollTop = container.scrollHeight; }, 100);
        }

        function closeSubScreen(id) {
            document.getElementById(id).classList.remove('open');
            triggerSensory('tap');
        }

        function sendChatMessage() {
            const input = document.getElementById('chat-message-input');
            const text = input.value.trim();
            if (!text || !currentChatPartner) return;
            
            triggerSensory('tap');
            const now = new Date();
            const timeStr = String(now.getHours()).padStart(2,'0') + ':' + String(now.getMinutes()).padStart(2,'0');
            
            if(!conversations[currentChatPartner]) conversations[currentChatPartner] = [];
            conversations[currentChatPartner].push({ sender: 'me', text, time: timeStr });
            
            const container = document.getElementById('chat-bubbles-list');
            const b = document.createElement('div');
            b.className = 'chat-bubble outgoing chat-bubble-animate';
            b.innerHTML = text + <div class="bubble-time"></div><div class="delivered-status">Delivered</div>;
            container.appendChild(b);
            
            input.value = '';
            container.scrollTop = container.scrollHeight;
            
            // Fake Reply Sequence
            setTimeout(() => {
                // Show typing indicator
                const typingB = document.createElement('div');
                typingB.className = 'typing-indicator chat-bubble-animate';
                typingB.id = 'typing-ind';
                typingB.innerHTML = '<div class="typing-dot"></div><div class="typing-dot"></div><div class="typing-dot"></div>';
                container.appendChild(typingB);
                container.scrollTop = container.scrollHeight;
                
                setTimeout(() => {
                    // Remove typing indicator and show message
                    const ind = document.getElementById('typing-ind');
                    if(ind) ind.remove();
                    
                    const partnerReplies = mockReplies[currentChatPartner] || ["Got it, thanks!"];
                    const replyText = partnerReplies[Math.floor(Math.random() * partnerReplies.length)];
                    conversations[currentChatPartner].push({ sender: 'them', text: replyText, time: timeStr });
                    
                    const replyB = document.createElement('div');
                    replyB.className = 'chat-bubble incoming chat-bubble-animate';
                    replyB.innerHTML = replyText + <div class="bubble-time"></div>;
                    container.appendChild(replyB);
                    
                    triggerSensory('success');
                    container.scrollTop = container.scrollHeight;
                }, 1500);
            }, 500);
        }

        // Trade Detail
        function openProductDetail(title, price, desc, img, seller) {
            triggerSensory('tap');
            const s = document.getElementById('subscreen-product-detail');
            s.innerHTML = 
                <div class="chat-header" style="position: absolute; top:0; left:0; right:0; z-index:10; background: linear-gradient(rgba(0,0,0,0.8), transparent); border:none;">
                    <span class="material-symbols-outlined ripple" style="cursor: pointer; color: #fff; padding: 8px; border-radius:50%; background:rgba(0,0,0,0.5);" onclick="closeSubScreen('subscreen-product-detail')">arrow_back</span>
                </div>
                <div style="flex: 1; overflow-y: auto; padding-bottom: 30px;" class="apple-spec-sheet">
                    <img src="" class="spec-hero-img">
                    <div class="spec-content">
                        <div class="condition-tag">Verified Condition</div>
                        <h3 class="spec-title"></h3>
                        <div class="spec-price"></div>
                        <p style="font-size: 14px; color: #8E8E93; line-height: 1.6; margin-bottom: 24px;"></p>
                        
                        <div class="spec-seller-card ripple" onclick="openChatDetail('')">
                            <div class="avatar-wrapper" style="width:40px; height:40px;">
                                <div style="width:100%; height:100%; background:#667C65; border-radius:50%; display:flex; align-items:center; justify-content:center; color:#fff; font-weight:800;"></div>
                                <div class="online-dot"></div>
                            </div>
                            <div style="flex:1;">
                                <h4 style="font-size:14px; font-weight:800; color:#fff;"></h4>
                                <p style="font-size:12px; color:#8E8E93;">Verified Student Seller</p>
                            </div>
                            <span class="material-symbols-outlined" style="color:#8E8E93;">chevron_right</span>
                        </div>
                        
                        <div class="product-action-grid">
                            <button class="product-action-btn btn-whatsapp ripple" onclick="triggerSensory('tap'); showToast('Opening WhatsApp...')">
                                <span class="material-symbols-outlined" style="font-size:18px;">chat</span> WhatsApp
                            </button>
                            <button class="product-action-btn btn-call ripple" onclick="triggerSensory('tap'); showToast('Calling Seller...')">
                                <span class="material-symbols-outlined" style="font-size:18px;">call</span> Call
                            </button>
                        </div>
                    </div>
                </div>
            ;
            s.classList.add('open');
        }
    </script>
</body>'''
    content = content[:js_start_idx] + new_script + '</html>'

# 4. Overwrite Talk list structure
talk_pattern = re.compile(r'<div class="chat-list" id="chat-list"[\s\S]*?</div>\s*</div>\s*<!-- 5. PROFILE SCREEN')
new_talk = '''<div class="chat-list" id="chat-list" style="overflow-y: auto; flex: 1;">
                                <div class="chat-row-enhanced ripple" onclick="openChatDetail('Muna Musonda')">
                                    <div class="avatar-wrapper"><img src="https://images.unsplash.com/photo-1506277886164-e25aa3f4ef7f?auto=format&fit=crop&w=100&q=80"><div class="online-dot"></div></div>
                                    <div class="chat-row-content"><h4>Muna Musonda</h4><p>Okay cool. Let me know when you push to GitHub.</p></div>
                                    <div class="chat-row-right"><span class="chat-time">10:46 AM</span></div>
                                </div>
                                <div class="chat-row-enhanced ripple" onclick="openChatDetail('Dr. Phiri')">
                                    <div class="avatar-wrapper"><div style="width:100%; height:100%; background:#1877F2; border-radius:50%; display:flex; align-items:center; justify-content:center; color:#fff; font-weight:800;">DP</div></div>
                                    <div class="chat-row-content"><h4>Dr. Phiri</h4><p>Your assignment submission was missing...</p></div>
                                    <div class="chat-row-right"><span class="chat-time">Yesterday</span><span class="unread-badge">1</span></div>
                                </div>
                                <div class="chat-row-enhanced ripple" onclick="openChatDetail('Student Council Hub')">
                                    <div class="avatar-wrapper"><div style="width:100%; height:100%; background:#EAB308; border-radius:50%; display:flex; align-items:center; justify-content:center; color:#fff; font-weight:800;"><span class="material-symbols-outlined">campaign</span></div></div>
                                    <div class="chat-row-content"><h4>Student Council Hub</h4><p>Reminder: The townhall meeting is at...</p></div>
                                    <div class="chat-row-right"><span class="chat-time">08:00 AM</span></div>
                                </div>
                                <div class="chat-row-enhanced ripple" onclick="openChatDetail('ICT Help Desk')">
                                    <div class="avatar-wrapper"><div style="width:100%; height:100%; background:#333; border-radius:50%; display:flex; align-items:center; justify-content:center; color:#fff; font-weight:800;"><span class="material-symbols-outlined">support_agent</span></div></div>
                                    <div class="chat-row-content"><h4>ICT Help Desk</h4><p>We have reset it manually. Your temporary...</p></div>
                                    <div class="chat-row-right"><span class="chat-time">Tuesday</span></div>
                                </div>
                                <div class="chat-row-enhanced ripple" onclick="openChatDetail('UNILUS Events')">
                                    <div class="avatar-wrapper"><div style="width:100%; height:100%; background:#EC4899; border-radius:50%; display:flex; align-items:center; justify-content:center; color:#fff; font-weight:800;"><span class="material-symbols-outlined">event_star</span></div></div>
                                    <div class="chat-row-content"><h4>UNILUS Events</h4><p>Cultural Night tickets are almost sold out!</p></div>
                                    <div class="chat-row-right"><span class="chat-time">11:00 AM</span><span class="unread-badge">2</span></div>
                                </div>
                            </div>
                        </div>

                        <!-- 5. PROFILE SCREEN'''
content = talk_pattern.sub(new_talk, content)

with open('campus-connect-landing/index.html', 'w', encoding='utf-8') as f:
    f.write(content)

print("Updated HTML.")
