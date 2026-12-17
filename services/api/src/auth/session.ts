import { UserProfile } from '@abbas-colab-gpu/shared';

export interface UserSessionData {
  sessionId: string;
  user?: UserProfile;
  encryptedAccessToken?: string;
  encryptedRefreshToken?: string;
  accessTokenExpiresAt?: number;
  scope?: string;
  oauthState?: string;
  codeVerifier?: string;
  lastActiveRuntimeId?: string;
  lastActiveRuntimeName?: string;
  idempotencyKeys?: Set<string>;
}

// In-memory session store (safe for local single-developer POC)
const sessions = new Map<string, UserSessionData>();

export function getSession(sessionId: string): UserSessionData | undefined {
  return sessions.get(sessionId);
}

export function saveSession(session: UserSessionData): void {
  sessions.set(session.sessionId, session);
}

export function destroySession(sessionId: string): void {
  sessions.delete(sessionId);
}

export function getAllSessions(): UserSessionData[] {
  return Array.from(sessions.values());
}

export function getSessionByState(state: string): UserSessionData | undefined {
  for (const session of sessions.values()) {
    if (session.oauthState === state) {
      return session;
    }
  }
  return undefined;
}
