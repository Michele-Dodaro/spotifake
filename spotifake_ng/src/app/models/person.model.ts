export enum Role {
      USER = 'USER',
  ADMIN = 'ADMIN'
}

export interface Person {
  id?: string;
  username: string;
  password?: string;
  role: Role;
}

export interface LoginRequest {
  username: string;
  password: string;
}