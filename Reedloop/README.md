# Reedloop Vibe 4.3

An offline musical sketchbook. Open assets/index.html in a modern browser or use the Android app. The Vibe package installs alongside original Reedloop. Its Vibe2 JSON drawings are separate from classic sequencer projects.

Tap Play for the example or New for blank paper. Try a dark line rising from bottom left to top right, a purple bass wave and gold bell dots. Touching down previews a sound. The scanner reads the page from left to right over four bars. Each color has its own rhythm and generated phrases. The vertical span in each of 64 time windows sets register, melodic variation and sometimes harmony. Black ink adds more drum hits as it rises. Crossings layer different colors. Ink stays freeform regardless of timing. The dot cycles four widths. Erase removes strokes. Remix changes the seed. Undo and redo cover up to 48 changes.

The most recent drawing is stored locally. Use the three-dot menu to export and reopen projects (512 KiB maximum). No network is needed. Back up before removing the app.

## Build
Use JDK 17, zip, Android SDK platform 35 and build tools 35.0.0. Set ANDROID_HOME and run bash build.sh. The script creates a local development certificate if absent. Use independent release signing for distribution. To run UI and audio tests install Python Playwright and its Chromium browser and run python test.py. CHROME optionally points to an existing Chromium executable.

## Audio
Original procedural Web Audio synthesis and patterns. Drums and strings include generated samples at 32 kHz. The other instruments use procedural synthesis. Code under MIT, see LICENSE.

## Genres in 2.1

The genre menu rearranges the current picture. Roles opens a full list for the selected style. At Groove speed the five arrangements run at 100, 146, 168, 122 and 80 BPM respectively. Drift and Rush move the tempo down or up by about 10%. Classic keeps the earlier feel settings and is selected for projects saved in 2.0. Export before updating to keep a backup.

Each style has its own part rhythms, bass pattern, chord choices, swing and drum accents. New styles share a minor key and a chord per bar across all eight pitched voices. Stroke height influences chord inversion, melody register, bass variation and drum density. The seed fixes the key, progression and phrase choices. The mixer lowers supporting parts in dense areas and ducks the bass on shared kick hits. Browser tests exercise the canvas, persistence, project migration and offline audio rendering across all five arrangements.

## Sound design in 2.2

Select FX + Roles to see the patch assigned to every marker and set effect depth during playback. The drawing saves a separate 0–100 setting per genre (default 75). Zero leaves the new instrument voices and drum tuning intact. Select Classic for the original synthesis and groove without the new effects layer.

Each bank defines eight two-oscillator patches, filter and amplitude envelopes, and a drum treatment using the existing four samples plus synthesized kick reinforcement and hats. Parallel stereo effects include chorus and gated ambience for Synthwave, swept filtering for Psytrance, break saturation for Jungle, digital quantization for IDM and modulated delays for Trip Hop. The code generates the notes from the sketch. No external recordings or downloads are required.

## Arrangements in 2.3

Evolve defaults on for the five styles. Find it under FX + Roles. The four passes change accompaniment patterns, brightness, fills and dynamics over sixteen bars. Turning it off repeats the first pass. The effect of these changes depends on which colors are drawn. Saved 2.0–2.2 drawings open with updated arrangements, while Classic keeps its previous synthesis and timing.

Synthwave uses held roots and moving octave parts. Psytrance reserves the downbeat for the kick. Jungle builds a fresh drum buffer from the onboard kit and slices it at playback. IDM layers five-, seven- and eleven-step patterns. Trip Hop delays the snare and uses seventh chords with an FM electric piano attack. Roles includes a drawing tip for each style.

## Drum engine 2.4

Use the gray Kick marker for a quarter-note pulse. Height sets strike strength. Short strokes between beats trigger a single kick at their first sixteenth. Where gray and black overlap, gray owns the kick and black plays the rest of the groove. Outside gray strokes the original black marker plays a complete kit. Jungle slices are built without embedded kicks to prevent doubling. Classic keeps the original rhythm and melodic synthesis with the new drum sounds.

The embedded bank holds 72 mono 32 kHz PCM one-shots. There are six instruments (kick, floor tom, rack tom, snare, closed hat and open hat), two kits, three velocity levels and two alternating variants per level. The acoustic-style samples are Sound-generated drum hits with synthesized transients, resonances and filtering. The electronic kit emphasizes modeled envelopes and oscillators. Variants include processed versions of the same source hits. These are not live studio multisamples. The engine applies slight seeded variation to timing, playback rate and level, keeps kicks on the clock and closes open hats on subsequent hat strikes.

Run python test.py for playback, drawing, gray kick isolation, overlap, alternation, phase and mix tests. The app works offline and needs no sample downloads. The signed APK is distributed separately. Build with your own development key. Never commit a signing key.

## Strings in 2.5

Pick the burgundy Strings marker. The selector between redo and the eraser sets the articulation of the next stroke. Auto follows the genre. Bow, Pluck and Stab remain attached to each line when switching genres. Low marks play lower strings, high marks play upper strings. At most the three most recent string strokes in a time column sound together. Export before upgrading if you need a backup. Previous versions cannot import a drawing that uses the new marker.

Auto uses a wide section in Synthwave, slow swells in Psytrance, orchestral stabs in Jungle, syncopated pizzicato in IDM, lyrical octave responses in Trip Hop and a pentatonic ensemble in Classic. Bowed transitions use overlapping releases, short pitch glides and delayed vibrato. The section uses seven isolated Sound-generated notes (five sustained, two plucked), trimmed, pitch-measured and converted to 32 kHz mono PCM. The sustained sounds have crossfaded loop regions. Pitches between samples are transposed. No network or external sample packs are required.

## Organ and synth voices in 2.6

Select the brown Organ marker. Its menu sets one voice for the whole sketch. Auto follows the genre. Changing voices while stopped auditions a note. Original restores the 2.5 organ and rhythm. Older drawings open in Auto unless you select Original. This setting survives export and is undoable.

Synthwave layers three oscillators through two cascaded low-pass filters. Psytrance adds a resonant pulsing sweep. Jungle and Trip Hop use contrasting tonewheel registrations, key percussion and different rotary speeds. IDM uses frequency modulation. Classic layers principal, flute and pedal tones through a synthesized stereo hall. These are original Web Audio approximations. No branded hardware or sampled instrument libraries are required for the organ voices.

## Quiet radio in 2.7

Tap Mix for eleven saved faders. Use Play inside the mixer to audition your drawing. Zero mutes a channel, 100 is unity and 120 gives extra headroom on the fader. Drums controls the black kit except bass drum. Kick controls the bass drum whether it comes from a black or gray stroke. Sparser fills and softer strikes is enabled by default. Disable it for firmer strikes and extra roll subdivisions. Reset mix restores the quieter defaults without changing the art. Older drawings load with these defaults too.

Flute and reed include filtered air and pitch movement. Glass and bell have separate decaying partials. Buzz has a detuned body, bass has low harmonics and keys use pitch-dependent FM and a hammer transient. Each channel has its own filter and compression settings with shared stereo room reflections. The bass ducks briefly when a kick sounds. Each genre has its own master EQ, compression and output trim before a soft limiter. The music remains generated locally. The processing and sounds differ from earlier versions even with matching settings.

## Drum complexity in 2.8

Select black Drums. The readout shows complexity while drawing and during playback. A continuous horizontal line alone at 0%, 25%, 50%, 75% or 100% schedules 8, 12, 24, 40 or 66 events over four bars with the default mix. Higher settings add hits around the same anchors. Roll accents begin at 87%. The six genres have different hit placement. A short isolated mark between beats can still trigger an onset. Overlapping black lines use the midpoint of their combined vertical extent. Gray replaces the kick in overlapping columns and keeps its own quarter-note pulse and velocity control. Leave gray out for the sparsest rhythm. Existing sketches use this new mapping automatically.

## Streaming in 3.0

Open Radio and enable Infinite radio. Each pair of four-bar passes shares one arrangement while the drawing and seed stay fixed. Leave Radio off for the previous looping behavior. Studio preserves the starting mix, Just chatting leaves more space for speech, Cozy gaming is a moderate reduction and BRB is close to full level. These are fixed mixes. Reedloop does not listen to the microphone.

Choose Paper, Transparent or Midnight. Play clean view hides the editor until you tap the drawing or press Escape. By default Android playback keeps the screen awake and stops when you leave the app. See the screen-off option below.

Export OBS source saves a standalone HTML snapshot with the drawing, engine and sounds. Copy it to the streaming computer and select it as a local file in an OBS Browser Source. Use Interact if the browser asks you to start audio. Check audio routing and levels in a short recording before going live. Re-export after changing a drawing. The HTML includes the drawing data, so share it only if you want others to have a copy.

Run test_stream.py with Playwright and CHROME set to a Chromium executable. Set DEMO to an output HTML path to keep the test scene. Browser tests exercise both export formats. Test the Android system file picker and OBS audio capture separately on the target devices.

## Paired remixes in 3.1

Infinite Radio plays the same musical decisions for two four-bar loops, then changes interpretation at loops 3, 5, 7 and onward. Key and tempo stay fixed. Natural sample alternation and effect tails can still differ between repeats. Sparse single-instrument sketches can sound similar across remixes.

For a second drawing, enable Infinite radio, expand Second drawing, and pin the current artwork. Return to the editor and open another drawing or start a new one. Enable Radio again if the loaded project has it turned off. In clean view and OBS the current drawing plays for four loops, followed by four loops of the pin. Both use the current project’s sound settings and share a continuous audio clock. Returning to the editor restores the current artwork. Clear pin removes the locally stored copy. Ordinary JSON saves contain only the current drawing. OBS snapshots include both, subject to the combined 512 KiB project limit.

## Radio recovery in 3.1.1

Radio checks the master signal locally. If four or more expected unmuted events span over 1.45 seconds of silence, it rebuilds the output graph without resetting the loop counter. Automatic rebuilds are at least ten seconds apart. The check does not use the microphone. It cannot hear system volume, Bluetooth routing or speakers.

If the artwork moves but sound drops out, tap the artwork to exit clean view and open Radio. The panel shows the loop number, signal activity, automatic restarts and skipped columns. Restart audio opens a fresh audio context and replays the current loop. A scheduling error skips the affected column so the next one can still play.

Use CHROME with test_radio.py for a real-time six-genre check and test_repair.py for forced output failures and mute handling. A real Android WebView test is still needed.

## Smooth playback in 3.1.2

Mix → Smooth playback defaults on in Android. This device preference uses two early reflections for room ambience, removes a parallel drum reverb, limits overlapping string strokes to three per column and reduces extra synth partials on busy beats. The display also draws less frequently. Turn it off for the full effects. OBS snapshots and browser sessions start with full effects by default.

Radio schedules up to 720 ms in Smooth playback or 480 ms in full quality ahead. A delay longer than the buffer can still be audible. The Late counter records clock adjustments. The master leaves more headroom and softens loud peaks. Overall playback is quieter.

Run test_stability.py with CHROME set to Chromium to exercise a 265 ms scheduling stall and render eleven simultaneous colors at maximum fader levels across all six genres.

## Android 3.2 background Radio (experimental)

Open Radio, enable Infinite radio and Play with screen off, then tap Play. This opt-in preference stays on this device. The setting allows the display to sleep. Switching apps or locking the phone keeps the existing Web Audio graph and remix position. Android media controls provide pause, resume and stop. On interruption or a noisy audio route event the service pauses and waits for manual resume. It ends after five minutes paused. Removing Reedloop from Recents ends playback.

The Android media playback service supplies an extra timing callback while hidden. It holds a partial wake lock during playback and releases it on pause or shutdown. No Internet or microphone permission is declared. Background playback costs battery. The engine still depends on the editor WebView. A killed or frozen renderer can end playback. The service stops if a hidden timing call goes unanswered for 15 seconds.

Run test_background.py with Playwright and CHROME set to Chromium. It simulates the Android bridge and checks the fallback clock with the browser timer disabled. On hardware also check the lock screen for at least six loops, pause and resume in system controls, disconnect headphones, return to the editor and stop playback. Confirm the media notification closes.

## Adaptive mixing in 3.3

Mix → Auto mix controls how the arrangement responds to the drawing. Balanced is the default, including for older projects without a mix setting. Choose Manual for the 3.2 mix. Voice space lowers the music and softens the midrange for speech. It does not access a microphone or follow the volume of a real voice.

Each beat, the engine estimates density from the ink and fader settings and ramps level and filter changes over time. It makes small lifts for sparse passages, trims dense beats and reduces low frequencies in keys, organ and strings when bass and kick overlap. The live dB number shows the planned beat adjustment before channel-specific offsets. It is not a loudness meter. Mutes and faders remain under your control. The selected mode is saved with the sketch and OBS snapshot. Voice space and Just chatting can be combined, which can sound especially quiet.

Run test_balance.py with CHROME set to Chromium to compare identical seeded arrangements in all three modes. MIX_DEMO can be set to a filename prefix to write the three stereo 32 kHz signed 16-bit renders.

## Creator tools in 3.4

Radio → Synth only switches the preview and export to modeled drums and strings. Standard remains the default. See CREATOR.md for the inventory method and export workflow. CREATOR-LICENSE-DRAFT.md is a proposal only. Run python audit_samples.py to check all 79 bundled PCM entries, and test_creator.py with CHROME set to Chromium to check sample removal and playback.

## Instrument sound in 3.5

The drum grid and density thresholds stay the same. Hi-hats have alternating accents, ghost hits use darker filters and the kick has gentler sub reinforcement. Synth only builds drumhead and cymbal resonances in memory at startup. Modeled string tones use frequency-dependent body resonances, a filtered noise component and separate harmonic decay for plucked notes. Bowed parts swell over the phrase and release into the next note. Keys, bells and winds have short note tails. Bass stays tightly gated.

The 79 embedded PCM assets are unchanged. The update applies to both standard and synth-only playback where appropriate. All features remain unlocked during testing. Run test_timbre.py with CHROME set to Chromium. Optionally set SOURCE to an older editor path and DEMO_PREFIX to a file prefix to capture the same 13-second stereo Trip Hop example from each sound bank as signed 16-bit PCM at 32 kHz.

## Radio controls in 3.6

Enable Infinite radio and press Play in the Radio panel. Choose Studio (1), Just chatting (2), Cozy gaming (3), BRB (4), Deep focus (5) or Late night (6). Changes fade across the instrument channels without restarting playback. The preset sits on top of the current drawing, faders and Auto mix. Studio returns to the full mix. The last selection is stored with the project.

Dip (D) drops playback to 25% amplitude, approximately −12 dB. Restore brings it back. Mute (M) silences playback without stopping the clock. Unmute returns to the previous level, including Dip. These controls apply only during playback. Stopping or restarting playback resets both. They are excluded from project saves and OBS snapshots.

Keyboard shortcuts work in the Radio panel and focused clean view while Infinite radio is enabled. In OBS, focus the source with Interact. Changes made inside a standalone scene last until reload. Export again from the editor to change the starting mix.

Run test_live.py with CHROME set to Chromium to check timing, mixer continuity, live attenuation, recovery behavior, layout and exported scene keys. Set DEMO to an HTML path to save a synth-only Deep focus example. All features remain unlocked for testing. No billing code or trial timer is enabled.

## 3.7 • Musical memory

Open Radio and enable Radio playback. Musical memory starts on and can be turned off independently. Draw two long, overlapping lead colors such as Flute and Reed. Add a low black stroke for a relaxed groove. Listen for a short theme, an answer, a quieter section and a variation, each lasting two loops. On loop nine the theme returns with a different player when the drawing allows. Paired artworks track their own cycles. Sparse drawings can leave out a theme or handoff. No new notes are placed outside your drawing.

The switch travels with saved projects and OBS exports. This version also fixes stroke height handling for organ movement and the drum density label.

Run python test_memory.py with Playwright and Chromium to check 18 loops per genre. Set CHROME to override the Chromium executable. Run python demo_memory.py with ffmpeg installed to export a Trip Hop OBS scene and a 30-second comparison of the first two bars of loops 1, 3, 5, 7 and 9. Set DEMO_DIR to an existing output folder if desired.

## 3.8 • Expressive strokes

In FX + Roles (Roles in Classic), toggle Expressive strokes. New sketches start enabled unless explicitly disabled. Older sketches without the option keep their previous sound until enabled. OBS exports include the switch.

Flute, reed, glass, buzz, bell and keys respond to local slope, bends, short marks and pen lifts. Try an arch beside a few dots. A rising stroke brightens the sound, a sharp reversal emphasizes a note, and separate short marks shorten its sustain. These gestures follow the horizontal playback grid. Same-color overlaps skip ambiguous accents. Drums retain vertical complexity and gray keeps its pulse. Run python test_gesture.py with Chromium and Playwright.

## 3.9 • Instrument fidelity

Drumstick strength shapes the treble and decay of the attack. Kit pieces sit at different positions across the stereo field. The kick stays centered. Bowed strings have less sliding between nearby pitches, a varying vibrato rate, and a short bow onset. The section shares wood and bridge resonances. Pizzicato has a separate pluck transient. Night analog and Resonant use independent oscillator drift, Cathedral models the start of pipe airflow, and rotary voices have a subtle key click. Existing drawings use the new sound automatically. Timing and drawing controls are unchanged.

Run python test_fidelity.py with Playwright and Chromium to check isolated drum, string and organ renders. Set SOURCE to an earlier editor HTML and DEMO_PREFIX to a file prefix to compare 4-second stereo renders at 32 kHz, signed 16-bit little-endian. Use test_timbre.py for mixed sound banks and test_stability.py for dense mixes.

## 4.0 • Drawing desk

The editor uses a dark surround, lightly dotted paper, and a unique waveform symbol for each marker. The color and name still identify the same instrument. Tap the corner brackets beside the pen size to expand the canvas. The current marker, undo, redo, eraser, width, transport and tempo stay available. Tap the brackets again to restore the palette. Wide screens move the tools beside the paper. Radio stage and OBS retain clean output. The audio engine and saved drawing format remain unchanged.

Run python test_layout.py with Playwright and Chromium to check the editor at ten viewport sizes. Set CHROME to override the browser executable.

## 4.0.1 • Playback timing

The scheduler keeps the original audio clock grid after a delayed callback. If a stall exceeds the buffer, elapsed steps are omitted so the next beat remains in time. Late counts recoveries and Missed steps counts omitted columns. Skips counts scheduling exceptions. Check these counters in Radio during playback.

Smooth playback requests a 32 kHz context with playback buffering, falling back to the browser default if unsupported. The longer queue can delay edits slightly. Turn it off under Mix for the original sound quality. Changing this option recreates the audio context.

Run test_clock.py to simulate an hour of delayed callbacks per genre and mode, then monitor one minute of live DnB Radio. Set BLOCKS to the number of ten-second intervals for longer runs. The clock test checks scheduling against the audio context. It cannot detect glitches at the phone speaker or Bluetooth output.

## 4.0.2 • Buffered Radio

Mix → Smooth playback enables advance rendering during Infinite radio. Playback uses the device-selected output rate. After the opening bar, the editor prepares a stereo bar at 32 kHz with two seconds of release audio. Unavailable or obsolete bars fall back to live synthesis. The queue holds only one upcoming bar. This trades some edit responsiveness for fewer simultaneous real-time sources. Long effects may decay differently across bar boundaries. Dip, mute and stop stay on the live output path. Turn Smooth playback off for fully live editing.

Open Radio and enable Infinite radio. Playback diagnostics appears below the play controls. Copy report captures the latest reading, which remains after stopping. The peak in dBFS is measured after the app volume control. The output timestamp, where available, indicates whether the browser reports output progress. Neither confirms audible speaker output. Restart audio recreates the audio context.

Run test_buffered.py for 14 loops of fast Radio, signal sampling, mute and report retention. test_stability.py measures the live column clock separately from offline rendering. test_clock.py counts sources created on the live context only.

## 4.1 • Steelpan and three new genres

Steelpan is the blue marker at the bottom right of the phone palette. Tap for a single pitched strike. A continuous stroke follows the genre rhythm and changes register with height. Mix has a separate Steelpan fader. Black Drums and gray Kick keep their own controls. Steelpan uses a synthesized mallet attack and four independently decaying tones. The original 11 instrument indices and six genre indices are unchanged. Older drawings retain their mixer and effect settings.

- Lo-fi uses 74 BPM, swung sevenths, worn electric keys and filtered cassette echoes.
- Dungeon synth uses 88 BPM, pipe melodies, harp figures, frame drum rhythms and stone hall reflections.
- Dark ambient uses 60 BPM, slow drones, distant metal and drifting delays.

Run test_steelpan.py to check migration, drawing, independent muting, pitch and buffered playback. Run demo_genres.py with Chromium, Playwright and ffmpeg for four eight-second clips. The solo is followed by the same picture in each new genre in the order above.

## 4.2 • Gallery

Open Gallery in the editor header. Give the current sketch a title or leave it blank for a dated title. Save stores an independent copy. Tap a thumbnail to open its drawing, arrangement seed, genre, effects, mix and Radio settings. Device preferences and the second pinned drawing remain separate. Use the star to favorite a copy, filter by title or genre, or use Edit to rename or delete. Deletion takes two taps.

Undo returns to the previous canvas during the session. Restore previous canvas at the bottom of Gallery keeps the last different nonempty canvas replaced by opening a gallery drawing. This single recovery slot survives restart. Gallery uses IndexedDB on this device. Clearing app data or uninstalling may erase it. Open each drawing you want to back up, then choose Gallery → Files & help → Export.

Run python test_gallery.py with Playwright and Chromium for restart, filtering, favorites, recovery and editing tests.

## Radio playlists in 4.3
Save drawings to Gallery, then open Radio playlists. Add drawings or favorites, arrange or shuffle the order, and choose 2, 4, 8 or 16 loops per drawing. Save list keeps the order on this device. Play list also works with unsaved changes. Lists reference Gallery entries and skip deleted drawings. Deleting a list leaves its drawings intact.

Radio repeats the queue with each drawing's genre, tempo and mix. Synth only and screen-off settings apply to the session. Back and Next cue a change at a bar boundary. Tap the artwork to show or hide controls. Stop restores the working drawing. Run python test_playlist.py for the mobile browser transition and persistence checks.
