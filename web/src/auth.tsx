import { createContext, useContext, useMemo, useState, type ReactNode } from 'react';
import { api, getToken, setToken } from './api';
import type { Staff } from './types';

type AuthState = {
  staff: Staff | null;
  ready: boolean;
  signIn: (email: string, password: string) => Promise<{ email: string; message: string }>;
  verify: (email: string, otp: string) => Promise<void>;
  signOut: () => void;
};

const Ctx = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [staff, setStaff] = useState<Staff | null>(() => {
    const raw = localStorage.getItem('ee_staff');
    return raw ? (JSON.parse(raw) as Staff) : null;
  });
  const [ready] = useState(true);

  const value = useMemo<AuthState>(
    () => ({
      staff: getToken() ? staff : null,
      ready,
      async signIn(email, password) {
        const step = await api.login(email, password);
        return { email: step.email, message: step.message };
      },
      async verify(email, otp) {
        const session = await api.verifyOtp(email, otp);
        setToken(session.accessToken);
        localStorage.setItem('ee_staff', JSON.stringify(session.staff));
        setStaff(session.staff);
      },
      signOut() {
        setToken(null);
        localStorage.removeItem('ee_staff');
        setStaff(null);
      },
    }),
    [staff, ready],
  );

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useAuth() {
  const ctx = useContext(Ctx);
  if (!ctx) throw new Error('Auth missing');
  return ctx;
}
