export function formatDuration(value: string | number | undefined): string {
  let total = 0;
  if (typeof value === 'number') {
    total = value;
  } else if (value) {
    const m = /^PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+(?:\.\d+)?)S)?$/.exec(value);
    if (m) {
      total = Number(m[1] ?? 0) * 3600 + Number(m[2] ?? 0) * 60 + Number(m[3] ?? 0);
    }
  }
  return formatSeconds(total);
}

export function formatSeconds(total: number): string {
  if (!isFinite(total) || total < 0) total = 0;
  const minutes = Math.floor(total / 60);
  const seconds = Math.floor(total % 60);
  return `${minutes}:${seconds.toString().padStart(2, '0')}`;
}

export function timeToSeconds(time: string | undefined): number {
  const m = /^(\d+):(\d+):(\d+)/.exec(time ?? '');
  return m ? Number(m[1]) * 3600 + Number(m[2]) * 60 + Number(m[3]) : 0;
}

export function formatListening(total: number): string {
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = Math.floor(total % 60);
  return `${h} h ${m} min ${s} s`;
}

export function pfpSrc(pfpUrl: string | undefined): string {
  if (!pfpUrl || pfpUrl === 'default.png') {
    return '/images/blue-circle-with-white-user.png';
  }

  if (/^https?:\/\/(?:commons\.wikimedia\.org|i\.pravatar\.cc)\//.test(pfpUrl)) {
    return `https://api.dicebear.com/7.x/avataaars/png?seed=${encodeURIComponent(pfpUrl)}`;
  }

  return /^https?:\/\//.test(pfpUrl) ? pfpUrl : `/pfp/${pfpUrl}`;
}

export function coverSrc(imageUrl: string | undefined, seed = ''): string {
  if (!imageUrl || /(^https?:\/\/)(?:[^/]+\.)?(?:mzstatic\.com|commons\.wikimedia\.org)\//.test(imageUrl)) {
    const ids = [10, 20, 24, 29, 43, 48, 64, 65, 106, 119, 180];
    const hash = Array.from(`${seed}|${imageUrl ?? ''}`).reduce(
      (value, character) => ((value * 31) + character.charCodeAt(0)) >>> 0,
      0,
    );
    return `https://picsum.photos/id/${ids[hash % ids.length]}/600/600`;
  }

  return imageUrl;
}
