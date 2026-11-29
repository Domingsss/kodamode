import { useAuthController } from './features/auth/controller/useAuthController';
import {
  getLanguageLevelLabel,
  getOccupationLabel,
  getTargetLanguageLabel,
  getTechAreaLabel,
} from './features/auth/model/auth.model';
import { AuthView } from './features/auth/view/AuthView';
import { HomeView } from './features/home/view/HomeView';
import { useNavigationController } from './features/navigation/controller/useNavigationController';
import { BottomNavBar } from './features/navigation/view/BottomNavBar';
import { PlaceholderTabView } from './shared/view/PlaceholderTabView';

export function App() {
  const auth = useAuthController();
  const { activeTab, selectTab } = useNavigationController();

  if (!auth.state.currentUser) {
    return (
      <div className="flex min-h-dvh w-full justify-center bg-[#0d0f17]">
        <div className="relative flex min-h-dvh w-full max-w-[430px] flex-col border-x border-[#242838] bg-[#14161f]">
          <main className="flex flex-1 flex-col">
            <AuthView
              state={auth.state}
              onStartFromWelcome={auth.goToLogin}
              onBackToWelcome={auth.goToWelcome}
              onLogin={auth.login}
              onStartRegister={auth.goToRegisterInfo}
              onBackStep={auth.goBackStep}
              onUpdatePersonalInfo={auth.updatePersonalInfo}
              onUpdateOnboarding={auth.updateOnboarding}
              onAdvanceStep={auth.advanceRegistrationStep}
            />
          </main>
        </div>
      </div>
    );
  }

  const { currentUser } = auth.state;

  return (
    <div className="flex min-h-dvh w-full justify-center bg-[#0d0f17]">
      <div className="relative flex min-h-dvh w-full max-w-[430px] flex-col border-x border-[#242838] bg-[#14161f]">
        <main className="flex flex-1 flex-col pb-6">
          {activeTab === 'home' && <HomeView />}
          {activeTab === 'tracks' && (
            <PlaceholderTabView
              title="Tracks"
              description="Trilhas de Backend (Java, .NET) e Dados (SQL, Python, PySpark, Databricks) em breve."
            />
          )}
          {activeTab === 'code-lab' && (
            <PlaceholderTabView
              title="Code Lab"
              description="Ambiente interativo com CodeMirror 6, sql.js e Pyodide em breve."
            />
          )}
          {activeTab === 'profile' && (
            <section className="flex flex-1 flex-col justify-center px-5 py-6">
              <div className="w-full rounded-2xl border-2 border-[#2a2f40] bg-[#1c1f2b] p-6">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-mono-code rounded-md bg-[#6246ea]/20 px-2.5 py-1 text-[11px] font-bold tracking-wider text-[#a799ff] uppercase">
                    {getTechAreaLabel(currentUser.techArea)}
                  </span>
                  <span className="font-mono-code rounded-md bg-[#f25f4c]/20 px-2.5 py-1 text-[11px] font-bold tracking-wider text-[#ff8b7b] uppercase">
                    {getTargetLanguageLabel(currentUser.targetLanguage)}
                  </span>
                </div>

                <h1 className="mt-3 text-xl font-black text-white">
                  {currentUser.name}
                </h1>
                <p className="mt-0.5 text-sm text-[#9ea5bd]">
                  {currentUser.email}
                </p>

                <dl className="mt-5 grid grid-cols-2 gap-2.5 text-left">
                  <div className="rounded-xl bg-[#14161f] p-3">
                    <dt className="text-[10px] font-extrabold tracking-wider text-[#6b728c] uppercase">
                      Idade & Ocupação
                    </dt>
                    <dd className="mt-1 text-xs font-bold text-white">
                      {currentUser.age} anos ·{' '}
                      {getOccupationLabel(currentUser.occupation)}
                    </dd>
                  </div>
                  <div className="rounded-xl bg-[#14161f] p-3">
                    <dt className="text-[10px] font-extrabold tracking-wider text-[#6b728c] uppercase">
                      Meta diária
                    </dt>
                    <dd className="font-mono-code mt-1 text-xs font-bold text-[#ff9f1c]">
                      {currentUser.dailyStudyMinutes} min / dia
                    </dd>
                  </div>
                  <div className="col-span-2 rounded-xl bg-[#14161f] p-3">
                    <dt className="text-[10px] font-extrabold tracking-wider text-[#6b728c] uppercase">
                      Nível em{' '}
                      {getTargetLanguageLabel(currentUser.targetLanguage)}
                    </dt>
                    <dd className="mt-1 text-xs font-bold text-white">
                      {getLanguageLevelLabel(currentUser.languageLevel)}
                    </dd>
                  </div>
                </dl>

                <button
                  type="button"
                  onClick={auth.logout}
                  className="mt-6 w-full cursor-pointer rounded-xl border-2 border-[#2a2f40] bg-[#14161f] py-2.5 text-xs font-black tracking-wide text-[#f25f4c] uppercase transition-colors hover:border-[#f25f4c]"
                >
                  Sair da conta
                </button>
              </div>
            </section>
          )}
        </main>

        <BottomNavBar activeTab={activeTab} onSelectTab={selectTab} />
      </div>
    </div>
  );
}
