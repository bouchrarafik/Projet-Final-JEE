export interface AuthRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  username: string;
  roles: string[];
}

export interface AppUser {
  id: number;
  username: string;
  email: string;
  roles: AppRole[];
}

export interface AppRole {
  id: number;
  roleName: string;
}
