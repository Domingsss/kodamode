import { useState, type FormEvent } from 'react';
import type { LoginCredentials } from '../model/auth.model';

interface LoginStepProps {
  error: string | null;
  onLogin: (credentials: LoginCredentials) => void;
  onStartRegister: () => void;
  onBackToWelcome: () => void;
}

export function LoginStep({
  error,
  onLogin,
  onStartRegister,
  onBackToWelcome,
}: LoginStepProps) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    onLogin({ email, password });
  }

  return (
    <div className="flex flex-1 flex-col justify-between px-5 pt-5 pb-7">
      <div>
        <div className="flex items-center justify-between">
          <button
            type="button"
            onClick={onBackToWelcome}
            aria-label="Voltar para início"
            className="flex h-9 w-9 cursor-pointer items-center justify-center rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] text-[#9ea5bd] transition-colors hover:border-[#3c435c] hover:text-white"
          >
            <svg
              aria-hidden="true"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2.5"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="h-4 w-4"
            >
              <path d="m15 18-6-6 6-6" />
            </svg>
          </button>

          <span className="font-mono-code text-[11px] font-bold tracking-wider text-[#8c93ab] uppercase">
            Acesso
          </span>
        </div>

        <div className="mt-7 flex flex-col items-center text-center">
          <div
            aria-hidden="true"
            className="flex h-14 w-14 items-center justify-center rounded-2xl border-b-4 border-[#472ec2] bg-[#6246ea] font-mono-code text-lg font-bold text-white shadow-lg"
          >
            &lt;/&gt;
          </div>
          <h1 className="mt-4 text-2xl font-black tracking-tight text-white">
            Entrar no Kodora
          </h1>
          <p className="mt-1.5 text-sm text-[#9ea5bd]">
            Continue sua sequência de estudos de onde parou.
          </p>
        </div>

        <form onSubmit={handleSubmit} className="mt-7 flex flex-col gap-4">
          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="login-email"
              className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
            >
              E-mail
            </label>
            <input
              id="login-email"
              type="email"
              autoComplete="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              placeholder="voce@exemplo.com"
              className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
            />
          </div>

          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="login-password"
              className="text-xs font-extrabold tracking-wider text-[#9ea5bd] uppercase"
            >
              Senha
            </label>
            <input
              id="login-password"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Digite sua senha"
              className="w-full rounded-xl border-2 border-[#2a2f40] bg-[#1c1f2b] px-4 py-3 text-sm font-semibold text-white placeholder-[#6b728c] outline-none transition-colors focus:border-[#6246ea]"
            />
          </div>

          {error && (
            <p
              role="alert"
              className="rounded-xl border border-[#f25f4c]/40 bg-[#f25f4c]/10 px-3.5 py-2.5 text-xs font-bold text-[#ff8b7b]"
            >
              {error}
            </p>
          )}

          <button
            type="submit"
            className="mt-2 w-full cursor-pointer rounded-2xl border-b-4 border-[#c43e2d] bg-[#f25f4c] py-3.5 text-sm font-black tracking-wide text-white uppercase shadow-[0_8px_20px_rgba(242,95,76,0.28)] transition-all hover:brightness-105 active:translate-y-0.5"
          >
            Entrar
          </button>
        </form>
      </div>

      <div className="mt-8 rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b] p-4 text-center">
        <p className="text-xs font-extrabold text-[#9ea5bd]">
          Ainda não tem conta?
        </p>
        <p className="mt-0.5 text-xs text-[#6b728c]">
          Crie seu perfil e monte sua trilha personalizada em menos de 1 minuto.
        </p>
        <button
          type="button"
          onClick={onStartRegister}
          className="mt-3 w-full cursor-pointer rounded-xl border-b-4 border-[#472ec2] bg-[#6246ea] py-2.5 text-xs font-black tracking-wide text-white uppercase transition-all hover:brightness-105 active:translate-y-0.5"
        >
          Sou novo · Criar conta
        </button>
      </div>
    </div>
  );
}
