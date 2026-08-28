// Web Audio API Synthesizer for Authentic Islamic Prayer Alerts & Notification Tones
import { NotificationSoundKey, SoundOption } from '../types';

export const SOUND_OPTIONS: SoundOption[] = [
  {
    key: 'makkah_adhan',
    label: 'Makkah Al-Mukarramah Adhan',
    category: 'Adhan',
    description: 'Traditional resonant Maqam Bayati melodic call from the Grand Mosque in Mecca.',
  },
  {
    key: 'madinah_adhan',
    label: 'Madinah Al-Munawwarah Adhan',
    category: 'Adhan',
    description: 'Serene, uplifting modal adhan phrase inspired by the Prophet\'s Mosque.',
  },
  {
    key: 'alaqsa_adhan',
    label: 'Al-Aqsa Mosque Adhan',
    category: 'Adhan',
    description: 'Historic, deep harmonic prayer call with warm reverberant resonance.',
  },
  {
    key: 'gentle_takbeer',
    label: 'Gentle Takbeer (Allāhu Akbar)',
    category: 'Adhan',
    description: 'Soft vocalic synth notes singing the opening takbeer phrase.',
  },
  {
    key: 'subtle_chime',
    label: 'Subtle Crystal Bell Chime',
    category: 'Chime & Tone',
    description: 'Discrete, peaceful multi-frequency chime designed for workplace and quiet spaces.',
  },
  {
    key: 'soft_beep',
    label: 'Classic Digital Azan Watch Beep',
    category: 'Chime & Tone',
    description: 'Traditional double-pulse ascending prayer tone.',
  },
  {
    key: 'standard_ping',
    label: 'Android 14 High-Priority Tone',
    category: 'System',
    description: 'Crisp, modern heads-up notification chime with soft acoustic decay.',
  },
];

let activeAudioCtx: AudioContext | null = null;
let currentPlayingCancel: (() => void) | null = null;

function getAudioContext(): AudioContext {
  if (!activeAudioCtx || activeAudioCtx.state === 'closed') {
    const AudioCtxClass = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    activeAudioCtx = new AudioCtxClass();
  }
  if (activeAudioCtx.state === 'suspended') {
    activeAudioCtx.resume();
  }
  return activeAudioCtx;
}

export function stopCurrentAlertAudio() {
  if (currentPlayingCancel) {
    currentPlayingCancel();
    currentPlayingCancel = null;
  }
}

/**
 * Play a synthesizer-generated melodic preview of the selected notification sound.
 * Returns a callback to stop playback or onEnd when finished.
 */
export function playAlertAudio(
  soundKey: NotificationSoundKey,
  onEnd?: () => void
): () => void {
  stopCurrentAlertAudio();

  const ctx = getAudioContext();
  let isCancelled = false;
  const timeoutIds: number[] = [];

  const masterGain = ctx.createGain();
  masterGain.gain.setValueAtTime(0.4, ctx.currentTime);
  masterGain.connect(ctx.destination);

  // Stop handler
  const cancel = () => {
    if (isCancelled) return;
    isCancelled = true;
    timeoutIds.forEach((id) => clearTimeout(id));
    try {
      masterGain.gain.cancelScheduledValues(ctx.currentTime);
      masterGain.gain.exponentialRampToValueAtTime(0.0001, ctx.currentTime + 0.15);
      setTimeout(() => {
        try {
          masterGain.disconnect();
        } catch {}
      }, 200);
    } catch {}
    if (onEnd) onEnd();
  };

  currentPlayingCancel = cancel;

  // Synthesize specific sound profiles
  if (soundKey === 'makkah_adhan') {
    // Maqam Bayati melodic notes: D4, Eb-half-flat, F4, G4, A4, G4, F4, D4
    const melody = [
      { freq: 293.66, dur: 0.6, type: 'triangle' }, // D4 - Al-
      { freq: 315.0, dur: 0.9, type: 'sine' },     // Eb~ - laa-
      { freq: 349.23, dur: 0.7, type: 'triangle' }, // F4 - hu
      { freq: 392.0, dur: 1.2, type: 'sine' },     // G4 - Ak-
      { freq: 440.0, dur: 0.8, type: 'triangle' }, // A4 - baaa-
      { freq: 392.0, dur: 0.9, type: 'sine' },     // G4 - rrr
      { freq: 349.23, dur: 0.7, type: 'triangle' }, // F4
      { freq: 293.66, dur: 1.6, type: 'sine' },     // D4
    ];
    playMelodySequence(ctx, masterGain, melody, cancel, onEnd, timeoutIds);
  } else if (soundKey === 'madinah_adhan') {
    // Maqam Rast / Nahawand serene phrase: C4, D4, E4, G4, F4, E4, D4, C4
    const melody = [
      { freq: 261.63, dur: 0.5, type: 'sine' },
      { freq: 293.66, dur: 0.7, type: 'sine' },
      { freq: 329.63, dur: 1.0, type: 'triangle' },
      { freq: 392.00, dur: 1.2, type: 'sine' },
      { freq: 349.23, dur: 0.6, type: 'sine' },
      { freq: 329.63, dur: 0.8, type: 'triangle' },
      { freq: 293.66, dur: 0.7, type: 'sine' },
      { freq: 261.63, dur: 1.8, type: 'sine' },
    ];
    playMelodySequence(ctx, masterGain, melody, cancel, onEnd, timeoutIds);
  } else if (soundKey === 'alaqsa_adhan') {
    // Maqam Hijaz phrase with rich lower octave resonance
    const melody = [
      { freq: 220.00, dur: 0.6, type: 'sawtooth' },
      { freq: 233.08, dur: 0.8, type: 'sine' },
      { freq: 277.18, dur: 1.1, type: 'triangle' },
      { freq: 293.66, dur: 1.3, type: 'sine' },
      { freq: 329.63, dur: 0.9, type: 'sine' },
      { freq: 277.18, dur: 0.9, type: 'triangle' },
      { freq: 220.00, dur: 1.8, type: 'sine' },
    ];
    playMelodySequence(ctx, masterGain, melody, cancel, onEnd, timeoutIds);
  } else if (soundKey === 'gentle_takbeer') {
    // Vocalic synth Takbeer
    const melody = [
      { freq: 329.63, dur: 0.5, type: 'sine' }, // Al-
      { freq: 392.00, dur: 0.9, type: 'triangle' }, // laaa-
      { freq: 440.00, dur: 0.6, type: 'sine' }, // hu
      { freq: 392.00, dur: 1.2, type: 'sine' }, // Ak-
      { freq: 329.63, dur: 1.5, type: 'sine' }, // bar
    ];
    playMelodySequence(ctx, masterGain, melody, cancel, onEnd, timeoutIds);
  } else if (soundKey === 'subtle_chime') {
    // Multi-frequency crystal chime: 528Hz (Love/Peace) + 1056Hz harmonic overtone
    playChime(ctx, masterGain, [528, 792, 1056, 1584], 3.2, cancel, onEnd);
  } else if (soundKey === 'soft_beep') {
    // Digital watch 2-tone pulse: 1200Hz, 1600Hz
    const melody = [
      { freq: 1200, dur: 0.12, type: 'square' },
      { freq: 0, dur: 0.08, type: 'sine' },
      { freq: 1600, dur: 0.18, type: 'square' },
      { freq: 0, dur: 0.12, type: 'sine' },
      { freq: 1200, dur: 0.12, type: 'square' },
      { freq: 0, dur: 0.08, type: 'sine' },
      { freq: 1600, dur: 0.28, type: 'square' },
    ];
    playMelodySequence(ctx, masterGain, melody, cancel, onEnd, timeoutIds);
  } else {
    // standard_ping: Dual-tone modern chime
    const melody = [
      { freq: 659.25, dur: 0.15, type: 'sine' }, // E5
      { freq: 880.00, dur: 0.65, type: 'sine' }, // A5
    ];
    playMelodySequence(ctx, masterGain, melody, cancel, onEnd, timeoutIds);
  }

  return cancel;
}

function playMelodySequence(
  ctx: AudioContext,
  masterGain: GainNode,
  notes: Array<{ freq: number; dur: number; type: string }>,
  cancel: () => void,
  onEnd: (() => void) | undefined,
  timeoutIds: number[]
) {
  let startTime = ctx.currentTime + 0.05;

  notes.forEach((note) => {
    if (note.freq <= 0) {
      startTime += note.dur;
      return;
    }

    const osc = ctx.createOscillator();
    const noteGain = ctx.createGain();

    osc.type = note.type as OscillatorType;
    osc.frequency.setValueAtTime(note.freq, startTime);

    // Warm envelope
    noteGain.gain.setValueAtTime(0.001, startTime);
    noteGain.gain.exponentialRampToValueAtTime(0.35, startTime + 0.06);
    noteGain.gain.setValueAtTime(0.35, startTime + note.dur * 0.7);
    noteGain.gain.exponentialRampToValueAtTime(0.0001, startTime + note.dur);

    // Secondary sub-harmonic for richness
    const subOsc = ctx.createOscillator();
    const subGain = ctx.createGain();
    subOsc.type = 'sine';
    subOsc.frequency.setValueAtTime(note.freq * 0.5, startTime);
    subGain.gain.setValueAtTime(0.001, startTime);
    subGain.gain.exponentialRampToValueAtTime(0.12, startTime + 0.08);
    subGain.gain.exponentialRampToValueAtTime(0.0001, startTime + note.dur);

    subOsc.connect(subGain);
    subGain.connect(masterGain);

    osc.connect(noteGain);
    noteGain.connect(masterGain);

    osc.start(startTime);
    osc.stop(startTime + note.dur);
    subOsc.start(startTime);
    subOsc.stop(startTime + note.dur);

    startTime += note.dur * 0.92; // slight legato overlap for vocal feel
  });

  const totalDurationMs = (startTime - ctx.currentTime + 0.3) * 1000;
  const timeoutId = window.setTimeout(() => {
    if (currentPlayingCancel === cancel) {
      currentPlayingCancel = null;
    }
    if (onEnd) onEnd();
  }, totalDurationMs);
  timeoutIds.push(timeoutId);
}

function playChime(
  ctx: AudioContext,
  masterGain: GainNode,
  freqs: number[],
  duration: number,
  cancel: () => void,
  onEnd: (() => void) | undefined
) {
  const startTime = ctx.currentTime + 0.05;

  freqs.forEach((freq, idx) => {
    const osc = ctx.createOscillator();
    const noteGain = ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, startTime);

    const amp = 0.25 / (idx + 1);
    noteGain.gain.setValueAtTime(0.0001, startTime);
    noteGain.gain.exponentialRampToValueAtTime(amp, startTime + 0.02);
    noteGain.gain.exponentialRampToValueAtTime(0.00001, startTime + duration);

    osc.connect(noteGain);
    noteGain.connect(masterGain);

    osc.start(startTime);
    osc.stop(startTime + duration);
  });

  setTimeout(() => {
    if (currentPlayingCancel === cancel) {
      currentPlayingCancel = null;
    }
    if (onEnd) onEnd();
  }, (duration + 0.2) * 1000);
}
