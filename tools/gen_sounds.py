#!/usr/bin/env python3
"""Synthesize placeholder Christmas Pack sound effects.

Writes 16-bit mono 44.1 kHz WAVs via the stdlib to shared-assets/sounds/.
If ffmpeg is on PATH, also encodes Ogg Vorbis (.ogg) for the game.
If ffmpeg is missing, the editions fall back to vanilla sound references
(no custom OGGs are required for the pack to work).

Sounds:
  candy_blaster_shoot.ogg   short downward pitch sweep ("pew")
  gift_open.ogg             ascending 4-note sparkle arpeggio
  jetpack_boost.ogg         0.5 s low rumble + noise
"""
import math
import random
import shutil
import struct
import subprocess
import wave
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "shared-assets" / "sounds"
OUT.mkdir(parents=True, exist_ok=True)

SR = 44100


def synth(dur, freq_fn, vol=0.6, decay=True, noise=0.0, seed=1):
    """Tone with frequency sweep freq_fn(t in 0..1), optional white noise."""
    rng = random.Random(seed)
    n = int(SR * dur)
    out, phase = [], 0.0
    for i in range(n):
        t = i / n
        phase += 2 * math.pi * freq_fn(t) / SR
        env = (1.0 - t) if decay else 1.0
        s = math.sin(phase) * vol * env
        if noise:
            s += (rng.random() * 2 - 1) * noise * env
        out.append(s)
    return out


def arpeggio(notes, note_dur=0.09, vol=0.5):
    out = []
    for i, f in enumerate(notes):
        out += synth(note_dur, lambda _t, f=f: f, vol=vol, seed=10 + i)
    return out


def main():
    sounds = {
        "candy_blaster_shoot": synth(0.22, lambda t: 1400 - 900 * t, vol=0.5, noise=0.15, seed=1),
        "gift_open": arpeggio([523.25, 659.25, 783.99, 1046.5]),
        "jetpack_boost": synth(0.5, lambda _t: 90.0, vol=0.35, decay=False, noise=0.35, seed=2),
    }

    for name, samples in sounds.items():
        wav_path = OUT / f"{name}.wav"
        with wave.open(str(wav_path), "w") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(SR)
            frames = b"".join(
                struct.pack("<h", max(-32767, min(32767, int(s * 32767)))) for s in samples
            )
            w.writeframes(frames)
        print(f"wrote {wav_path.relative_to(ROOT)}")

    ffmpeg = shutil.which("ffmpeg")
    if ffmpeg is None:
        print("ffmpeg not found -> skipping OGG encoding.")
        print("The editions will use vanilla sound references (custom OGGs are optional).")
        return

    for name in sounds:
        wav_path = OUT / f"{name}.wav"
        ogg_path = OUT / f"{name}.ogg"
        subprocess.run(
            [ffmpeg, "-y", "-loglevel", "error", "-i", str(wav_path),
             "-c:a", "libvorbis", "-q:a", "4", str(ogg_path)],
            check=True,
        )
        print(f"wrote {ogg_path.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
