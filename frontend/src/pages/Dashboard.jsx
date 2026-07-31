import React, { useState, useEffect } from 'react';
import { api, useAuth } from '../context/AuthContext';
import { Clock, Calendar, AlertTriangle, CheckCircle, RefreshCw, Star, Play } from 'lucide-react';

export default function Dashboard({ onStartTimer, onRateBlock }) {
  const { user } = useAuth();
  const [blocks, setBlocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [generating, setGenerating] = useState(false);

  useEffect(() => {
    fetchTodayBlocks();
  }, []);

  const fetchTodayBlocks = async () => {
    setLoading(true);
    try {
      const res = await api.get('/study-blocks');
      setBlocks(res.data);
    } catch (err) {
      console.error(err);
      setError('Failed to fetch study blocks');
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateDefault = async () => {
    setGenerating(true);
    setError('');
    try {
      const today = new Date().toISOString().split('T')[0];
      const nextWeek = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0];

      await api.post('/study-blocks/generate', {
        startDate: today,
        endDate: nextWeek
      });
      await fetchTodayBlocks();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate schedule. Ensure you have subjects configured first!');
    } finally {
      setGenerating(false);
    }
  };

  // Filter study blocks scheduled for today
  const todayStr = new Date().toISOString().split('T')[0];
  const todayBlocks = blocks.filter(b => b.startTime.startsWith(todayStr));

  // Compute minutes logged vs target
  const minutesLoggedToday = todayBlocks.reduce((acc, b) => acc + b.minutesLogged, 0);
  const targetMinutesToday = (user ? user.dailyStudyHours : 4) * 60;
  const progressPercent = Math.min(100, Math.round((minutesLoggedToday / targetMinutesToday) * 100));

  // SVG parameters for progress ring
  const radius = 60;
  const stroke = 10;
  const normalizedRadius = radius - stroke * 2;
  const circumference = normalizedRadius * 2 * Math.PI;
  const strokeDashoffset = circumference - (progressPercent / 100) * circumference;

  // Check for any scheduled day with burnout warning
  const dayBlockCounts = {};
  blocks.forEach(b => {
    const day = b.startTime.split('T')[0];
    dayBlockCounts[day] = (dayBlockCounts[day] || 0) + 1;
  });
  const hasBurnoutWarning = Object.values(dayBlockCounts).some(count => count > 8);

  return (
    <div className="space-y-8 animate-fade-in">
      {/* Header Banner */}
      <div className="bg-gradient-to-r from-blue-600 to-indigo-600 rounded-2xl p-6 md:p-8 text-white shadow-lg relative overflow-hidden">
        <div className="relative z-10 space-y-2">
          <h1 className="text-3xl font-extrabold tracking-tight">
            Welcome back, {user ? user.username : 'Scholar'}!
          </h1>
          <p className="text-blue-100 max-w-xl text-sm md:text-base">
            Your adaptive study plan is fully synchronized. Your daily focus is currently optimized for upcoming exams.
          </p>
        </div>
        <div className="absolute top-0 right-0 h-40 w-40 bg-white/10 rounded-full -mr-10 -mt-10 blur-xl"></div>
      </div>

      {/* Burnout warning trigger banner */}
      {hasBurnoutWarning && (
        <div className="p-4 bg-amber-50 dark:bg-amber-950/20 border border-amber-200 dark:border-amber-800 rounded-xl flex items-start space-x-3 text-amber-800 dark:text-amber-400">
          <AlertTriangle className="flex-shrink-0 mt-0.5" />
          <div>
            <h3 className="font-bold text-sm">Burnout Warning Detected</h3>
            <p className="text-xs text-amber-700 dark:text-amber-500 mt-1">
              You have scheduled more than 8 hours of study sessions on some days. Consider adjusting your available study hours.
            </p>
          </div>
        </div>
      )}

      {/* Dashboard Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">

        {/* Progress Ring Card */}
        <div className="bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 flex flex-col items-center text-center justify-between min-h-[320px]">
          <div>
            <h3 className="text-lg font-bold text-slate-800 dark:text-slate-100">
              Daily Goal Progress
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
              Based on {user ? user.dailyStudyHours : 4} hours goal ({targetMinutesToday} mins)
            </p>
          </div>

          <div className="relative my-4">
            <svg height={radius * 2} width={radius * 2}>
              <circle
                stroke="rgba(226, 232, 240, 0.5)"
                fill="transparent"
                strokeWidth={stroke}
                r={normalizedRadius}
                cx={radius}
                cy={radius}
              />
              <circle
                stroke="#2563eb"
                fill="transparent"
                strokeWidth={stroke}
                strokeDasharray={circumference + ' ' + circumference}
                style={{ strokeDashoffset }}
                strokeLinecap="round"
                r={normalizedRadius}
                cx={radius}
                cy={radius}
                className="progress-ring-circle transition-all duration-300"
              />
            </svg>
            <div className="absolute inset-0 flex flex-col items-center justify-center">
              <span className="text-2xl font-extrabold text-slate-800 dark:text-slate-100">
                {progressPercent}%
              </span>
              <span className="text-xs text-slate-500 dark:text-slate-400">
                done
              </span>
            </div>
          </div>

          <div className="text-sm font-semibold text-slate-700 dark:text-slate-300">
            {minutesLoggedToday} / {targetMinutesToday} minutes studied today
          </div>
        </div>

        {/* Today's Study Sessions */}
        <div className="lg:col-span-2 bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 flex flex-col justify-between min-h-[320px]">
          <div>
            <div className="flex justify-between items-center mb-6">
              <h3 className="text-lg font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
                <Clock className="text-blue-500" />
                <span>Today's Study Blocks</span>
              </h3>
              <button
                onClick={fetchTodayBlocks}
                className="p-1.5 hover:bg-slate-100 dark:hover:bg-slate-700 text-slate-500 dark:text-slate-400 rounded-lg transition-colors"
                title="Refresh blocks"
              >
                <RefreshCw size={16} />
              </button>
            </div>

            {loading ? (
              <p className="text-slate-500 text-sm text-center py-8">Loading sessions...</p>
            ) : todayBlocks.length === 0 ? (
              <div className="text-center py-8 space-y-4">
                <p className="text-slate-500 text-sm">No study blocks scheduled for today.</p>
                <button
                  onClick={handleGenerateDefault}
                  disabled={generating}
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg text-sm transition-colors"
                >
                  {generating ? 'Generating Schedule...' : 'Generate 1-Week Adaptive Plan'}
                </button>
                {error && <p className="text-xs text-red-500 mt-2">{error}</p>}
              </div>
            ) : (
              <div className="space-y-4 max-h-[300px] overflow-y-auto pr-1">
                {todayBlocks.map((block) => (
                  <div
                    key={block.id}
                    className="p-4 rounded-xl border border-slate-100 dark:border-slate-700/50 bg-slate-50 dark:bg-slate-700/40 flex items-center justify-between hover:shadow-sm transition-shadow"
                  >
                    <div className="space-y-1">
                      <div className="flex items-center space-x-2">
                        <span className="font-semibold text-slate-800 dark:text-slate-100 text-sm">
                          {block.title}
                        </span>
                        {block.isReview && (
                          <span className="px-2 py-0.5 bg-indigo-100 dark:bg-indigo-900/40 text-indigo-700 dark:text-indigo-400 rounded text-[10px] font-bold">
                            Review
                          </span>
                        )}
                      </div>
                      <div className="text-xs text-slate-500 dark:text-slate-400">
                        {block.startTime.split('T')[1].substring(0, 5)} - {block.endTime.split('T')[1].substring(0, 5)}
                      </div>
                      {block.minutesLogged > 0 && (
                        <div className="text-[11px] text-green-600 dark:text-green-400 font-medium flex items-center space-x-1">
                          <CheckCircle size={12} />
                          <span>{block.minutesLogged} mins logged</span>
                        </div>
                      )}
                    </div>

                    <div className="flex items-center space-x-2">
                      <button
                        onClick={() => onStartTimer(block)}
                        className="p-2 bg-blue-50 hover:bg-blue-100 dark:bg-blue-950/40 dark:hover:bg-blue-900/60 text-blue-600 dark:text-blue-400 rounded-lg transition-colors flex items-center space-x-1"
                        title="Start Pomodoro Timer"
                      >
                        <Play size={16} />
                        <span className="text-xs font-semibold">Study</span>
                      </button>

                      <button
                        onClick={() => onRateBlock(block)}
                        className="p-2 bg-slate-100 hover:bg-slate-200 dark:bg-slate-700 dark:hover:bg-slate-600 text-slate-600 dark:text-slate-300 rounded-lg transition-colors flex items-center"
                        title="Rate Confidence"
                      >
                        <Star size={16} />
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

      </div>
    </div>
  );
}
