# Reedloop Vibe 3.4 • Creator guide

## Preparing an OBS scene

1. Open Radio and choose Synth only. Listen to the new percussion and strings before going live. Toggling the sound bank during playback restarts the arrangement.
2. Choose a mix and backdrop. Check the second drawing setting so you only include artwork you intend to share.
3. Export the OBS HTML. Keep it and the project JSON with the app version and your own notes about the artwork. Re-export after changes.
4. Load the HTML as a local browser source and make a short test recording. Check speech, music levels and transitions on the actual streaming computer.

Synth only generates drums and strings locally from pitch sweeps, noise and harmonic oscillators. This export strips the bundled PCM data. The standard editor, APK and standard OBS export still include all 79 sample entries. The software notice is embedded in each HTML file. A JSON project alone does not contain the audio engine.

## Evidence and limits

The 3.4 inventory lists 72 drum variants and seven string notes. Each row identifies the decoded signed 16-bit mono PCM by SHA-256. Running `python audit_samples.py` checks for changes against that inventory. Integrity does not establish ownership.

For the initial comparison we downmixed 17 local stereo WAVs from the Sound workspace and resampled to 32 kHz. We compared energy-normalized waveforms using the largest absolute cross-correlation over all time offsets. The candidate rule requires similarity of at least 0.75 and a margin of at least 0.15 above the next file. These thresholds are screening choices. They are not probabilities. Twelve drum variants and all seven string notes passed. The remaining 60 drum variants have no confident individual mapping. Synthesis, filtering, time shifts and layering can change the result.

The raw WAVs are not distributed. Rebuilding the candidate columns needs the original local files, NumPy and SciPy. Run `python audit_samples.py --rebuild-from DIRECTORY` only to replace the inventory using the original sound-* folders. The export test in test_creator.py checks both HTML generation paths using Chromium and a simulation of the Android file writer.

## Before commercial release

Keep the creator terms in draft until the rights holder has reviewed them. Check the original generation records and applicable terms for the standard assets, including redistribution in apps and HTML. Recover the missing processing history or replace the unresolved assets with documented synthesis before claiming full traceability. Check platform rules for the intended use. Shared instruments and patterns can produce similar results. Avoid promises of exclusivity, no claims or guaranteed monetization.

Reference pages reviewed for this release

- [OpenAI Terms of Use](https://openai.com/policies/terms-of-use/)
- [YouTube Content ID reference eligibility](https://support.google.com/youtube/answer/2605065?hl=en)
