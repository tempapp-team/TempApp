export interface RegisterRequest { email: string; password: string; displayName: string; timezone?: string }
export interface LoginRequest { email: string; password: string }
export interface RefreshRequest { refreshToken: string }
export interface LoginResponse { accessToken: string; refreshToken: string; tokenType: 'Bearer'; expiresIn: number }
export interface User { id: string; email: string; displayName: string; timezone: string | null; createdAt: string }