import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { PlayerService } from './player';
import { SongService } from './song';

class FakeAudio extends EventTarget {
  src = '';
  paused = true;
  currentTime = 0;
  duration = 90;
  play = vi.fn((): Promise<void> => {
    this.paused = false;
    this.dispatchEvent(new Event('play'));
    return Promise.resolve();
  });
  pause = vi.fn(() => {
    this.paused = true;
    this.dispatchEvent(new Event('pause'));
  });
  removeAttribute = vi.fn(() => { this.src = ''; });
}

describe('PlayerService', () => {
  let audio: FakeAudio;
  let player: PlayerService;

  beforeEach(() => {
    audio = new FakeAudio();
    vi.stubGlobal('Audio', vi.fn(function () { return audio; }));
    TestBed.configureTestingModule({
      providers: [{ provide: SongService, useValue: { getStreamUrl: (id: number) => `/api/songs/${id}/stream` } }],
    });
    player = TestBed.inject(PlayerService);
  });

  afterEach(() => vi.unstubAllGlobals());

  it('plays, pauses, resumes and seeks the selected song', () => {
    const song = { id: 1, name: 'Track' };
    player.play(song);
    expect(audio.src).toBe('/api/songs/1/stream');
    expect(player.playing()).toBe(true);
    audio.dispatchEvent(new Event('loadedmetadata'));
    player.seek(45);
    expect(audio.currentTime).toBe(45);
    player.play(song);
    expect(player.playing()).toBe(false);
    player.play(song);
    expect(player.playing()).toBe(true);
    expect(audio.currentTime).toBe(45);
  });

  it('reports playback failures and clears the error for another song', async () => {
    audio.play.mockImplementationOnce(() => Promise.reject(new Error('unavailable')));
    player.play({ id: 1, name: 'Missing' });
    await Promise.resolve();
    expect(player.error()).toContain('Impossibile riprodurre');
    player.play({ id: 2, name: 'Available' });
    expect(player.error()).toBeNull();
    expect(player.position()).toBe(0);
    expect(player.length()).toBe(0);
  });

  it('ignores a rejected play request superseded by another track', async () => {
    let rejectFirst: (reason?: unknown) => void = () => {};
    audio.play.mockImplementationOnce(() => new Promise<void>((_, reject) => { rejectFirst = reject; }));
    player.play({ id: 1, name: 'First' });
    player.play({ id: 2, name: 'Second' });
    rejectFirst(new Error('interrupted'));
    await Promise.resolve();
    expect(player.error()).toBeNull();
    expect(player.current()?.id).toBe(2);
  });

  it('explains that seeded placeholder songs do not contain audio', () => {
    player.play({ id: 1, name: 'Demo', songUrl: 'https://example.com/audio/demo.mp3' });
    expect(audio.play).not.toHaveBeenCalled();
    expect(player.error()).toContain('non contiene un file audio');
    player.toggle();
    expect(audio.play).not.toHaveBeenCalled();
  });
});
