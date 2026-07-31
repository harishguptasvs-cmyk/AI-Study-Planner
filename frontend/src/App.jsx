import React, { useState, useEffect } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import CalendarView from './pages/CalendarView';
import SubjectsConfig from './pages/SubjectsConfig';
import Analytics from './pages/Analytics';
import AdminDashboard from './pages/AdminDashboard';
import PublicTimeline from './pages/PublicTimeline';
import Navbar from './components/Navbar';
import PomodoroTimer from './components/PomodoroTimer';
import { Star, CheckCircle, Clock } from 'lucide-react';
import { api } from './context/AuthContext';

function AppContent() {
  const { token, loading } = useAuth();
  const [isRegister, setIsRegister] = useState(false);
  const [currentTab, setCurrentTab] = useState('dashboard');

  // Pomodoro and Rating Modal states
  const [activeTimerBlock, setActiveTimerBlock] = useState(null);
  const [activeRatingBlock, setActiveRatingBlock] = useState(null);
  const [ratingStars, setRatingStars] = useState(3);
  const [ratingLoading, setRatingLoading] = useState(false);

  // Read-only share link detection from URL path
  const path = window.location.pathname;
  const isPublicTimelinePath = path.startsWith('/public/timeline/');
  if (isPublicTimelinePath) {
    const userId = path.split('/').pop();
    return <PublicTimeline userId={userId} />;
  }

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-900 transition-colors duration-200">
        <p className="text-slate-500 font-semibold">Synchronizing study profile...</p>
      </div>
    );
  }

  if (!token) {
    return isRegister ? (
      <Register onToggleAuth={() => setIsRegister(false)} />
    ) : (
      <Login onToggleAuth={() => setIsRegister(true)} />
    );
  }

  const handleRateBlockSubmit = async (e) => {
    e.preventDefault();
    setRatingLoading(true);
    try {
      await api.patch(`/api/study-blocks/${activeRatingBlock.id}/rate`, {
        confidenceRating: parseInt(ratingStars),
      });
      setActiveRatingBlock(null);
      setRatingStars(3);
      alert('Confidence rating saved successfully!');
    } catch (err) {
      console.error(err);
      alert('Failed to save rating');
    } finally {
      setRatingLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 text-slate-800 dark:text-slate-100 transition-colors duration-200 pb-12">
      <Navbar currentTab={currentTab} setCurrentTab={setCurrentTab} />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-8">
        {currentTab === 'dashboard' && (
          <Dashboard
            onStartTimer={(block) => setActiveTimerBlock(block)}
            onRateBlock={(block) => setActiveRatingBlock(block)}
          />
        )}
        {currentTab === 'calendar' && <CalendarView />}
        {currentTab === 'subjects' && <SubjectsConfig />}
        {currentTab === 'analytics' && <Analytics />}
        {currentTab === 'admin' && <AdminDashboard />}
      </main>

      {/* Pomodoro Timer Modal Overlay */}
      {activeTimerBlock && (
        <PomodoroTimer
          block={activeTimerBlock}
          onClose={() => setActiveTimerBlock(null)}
          onTimeLogged={() => {}}
        />
      )}

      {/* Post-Session 1-5 Stars Confidence Rating Modal Overlay */}
      {activeRatingBlock && (
        <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 animate-fade-in">
          <div className="bg-white dark:bg-slate-800 max-w-sm w-full p-6 rounded-2xl shadow-2xl border border-slate-100 dark:border-slate-700 space-y-6">
            <div className="text-center">
              <span className="px-2.5 py-1 bg-green-100 dark:bg-green-950/40 text-green-700 dark:text-green-400 rounded-full text-xs font-bold">
                Session Finished
              </span>
              <h3 className="text-lg font-bold text-slate-850 dark:text-slate-100 mt-3">
                Rate Your Confidence
              </h3>
              <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                How confident do you feel about: <br />
                <span className="font-semibold text-slate-700 dark:text-slate-300">
                  {activeRatingBlock.title}
                </span>
              </p>
            </div>

            <form onSubmit={handleRateBlockSubmit} className="space-y-6 text-center">
              {/* Star selector */}
              <div className="flex justify-center space-x-2">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    onClick={() => setRatingStars(star)}
                    className="p-1 hover:scale-110 transition-transform"
                  >
                    <Star
                      size={32}
                      className={
                        star <= ratingStars
                          ? 'fill-amber-400 text-amber-400'
                          : 'text-slate-300 dark:text-slate-600'
                      }
                    />
                  </button>
                ))}
              </div>

              <div className="flex space-x-3">
                <button
                  type="button"
                  onClick={() => setActiveRatingBlock(null)}
                  className="w-1/2 py-2 border border-slate-300 dark:border-slate-600 rounded-xl text-slate-700 dark:text-slate-300 hover:bg-slate-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={ratingLoading}
                  className="w-1/2 py-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-xl"
                >
                  {ratingLoading ? 'Submitting...' : 'Save Rating'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <ThemeProvider>
        <AppContent />
      </ThemeProvider>
    </AuthProvider>
  );
}
