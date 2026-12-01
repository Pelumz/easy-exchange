import { useState, type FormEvent } from 'react';
import { useAuth } from '../auth';

export default function Login() {
  const { signIn, verify } = useAuth();
  const [email, setEmail] = useState('owner@easyexchange.demo');
  const [password, setPassword] = useState('EasyPass123!');
  const [otp, setOtp] = useState('');
  const [step, setStep] = useState<'password' | 'otp'>('password');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      if (step === 'password') {
        const res = await signIn(email, password);
        setMessage(res.message);
        setStep('otp');
      } else {
        await verify(email, otp);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Sign-in failed');
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="login">
      <div className="login-panel">
        <img src="/mark.svg" alt="" className="login-mark" />
        <h1>EasyExchange</h1>
        <p>Staff console for EXNG cards, collect, and backing. Not QuickEx.</p>
        <form onSubmit={onSubmit}>
          {step === 'password' ? (
            <>
              <label>
                Work email
                <input value={email} onChange={(e) => setEmail(e.target.value)} autoComplete="username" />
              </label>
              <label>
                Password
                <input
                  type="password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  autoComplete="current-password"
                />
              </label>
            </>
          ) : (
            <label>
              6-digit code
              <input value={otp} onChange={(e) => setOtp(e.target.value)} inputMode="numeric" autoFocus />
            </label>
          )}
          {message && <p className="hint">{message}</p>}
          {error && <p className="err">{error}</p>}
          <button type="submit" disabled={busy}>
            {busy ? 'Please wait…' : step === 'password' ? 'Continue' : 'Enter console'}
          </button>
        </form>
        <p className="fine">Demo OTP is fixed for the CEO walkthrough.</p>
      </div>
    </div>
  );
}
