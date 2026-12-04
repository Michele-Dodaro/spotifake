import { Album } from './album.model';
import { Genre } from './genre.model';

export interface Song {
  id?: number;
  name: string;
  imageUrl?: string;
  songUrl?: string;
  duration?: string | number;
  album?: Partial<Album>;
  genre?: Partial<Genre>;
}
