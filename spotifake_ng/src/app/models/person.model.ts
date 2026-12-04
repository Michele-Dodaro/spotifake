export enum Role {
  USER = 'USER',
  ARTIST = 'ARTIST',
  ADMIN = 'ADMIN'
}

export interface Person {
  id?: number;
  username: string;
  password?: string;
  pfpUrl?: string;
  time?: string;
  role: Role;
}

export interface LoginRequest {
  username: string;
  password: string;
}
