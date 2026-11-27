import { Person } from './person.model';

export interface Album {
  id?: string;
  name: string;
  person?: Partial<Person>;
}