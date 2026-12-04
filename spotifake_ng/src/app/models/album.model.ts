import { Person } from './person.model';

export interface Album {
  id?: number;
  name: string;
  imageUrl?: string;
  person?: Partial<Person>;
}
