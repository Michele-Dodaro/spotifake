import { Album } from './album.model';
import { Genre } from './genre.model';

export interface Song {
  id?: string;
  name: string;
  songUrl?: string;
  duration?: string;
  album?: Partial<Album>;
  genre?: Partial<Genre>;
}