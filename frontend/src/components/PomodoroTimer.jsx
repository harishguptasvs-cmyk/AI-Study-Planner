import React, { useState, useEffect } from 'react';
import { api } from '../context/AuthContext';
import { Play, Pause, RotateCcw, CheckCircle, Clock } from 'lucide-react';

export default function PomodoroTimer({ block, onClose, onTimeLogged }) {
  const [minutes, setMinutes] = useState(25);
  const [seconds, setSeconds] = useState(0);
  const [isActive, setIsActive] = useState(false);
  const [syncing, setSyncing] = useState(false);
  const [loggedMinutes, setLoggedMinutes] = useState(0);

  useEffect(() => {
    let interval = null;
    if (isActive) {
      interval = setInterval(() => {
        if (seconds === 0) {
          if (minutes === 0) {
            // Timer finished!
            handleSessionCompleted();
            clearInterval(interval);
          } else {
            setMinutes(minutes - 1);
            setSeconds(59);
          }
        } else {
          setSeconds(seconds - 1);
        }
      }, 1000);
    } else {
      clearInterval(interval);
    }
    return () => clearInterval(interval);
  }, [isActive, minutes, seconds]);

  // Track actual minutes spent
  useEffect(() => {
    let elapsedSecs = 0;
    let clock = null;
    if (isActive) {
      clock = setInterval(() => {
        elapsedSecs++;
        if (elapsedSecs >= 60) {
          setLoggedMinutes((prev) => prev + 1);
          syncMinutesToServer(1); // Auto-sync 1 minute at a time!
          elapsedSecs = 0;
        }
      }, 1000);
    }
    return () => clearInterval(clock);
  }, [isActive]);

  const syncMinutesToServer = async (mins) => {
    try {
      await api.patch(`/api/study-blocks/${block.id}/log-time`, {
        minutesLogged: mins
      });
      if (onTimeLogged) onTimeLogged();
    } catch (err) {
      console.error('Failed to auto-sync logged minutes', err);
    }
  };

  const handleSessionCompleted = async () => {
    setIsActive(false);
    setSyncing(true);
    // Log final leftover/standard 25 minutes session completion
    try {
      alert(`Fantastic job! You completed a Pomodoro focus sprint for ${block.title}.`);
      onClose();
    } catch (err) {
      console.error(err);
    } finally {
      setSyncing(false);
    }
  };

  const toggleTimer = () => setIsActive(!isActive);

  const resetTimer = () => {
    setIsActive(false);
    setMinutes(25);
    setSeconds(0);
  };

  return (
    <div className="fixed inset-0 bg-black/60 flex items-center justify-center z-50 animate-fade-in">
      <div className="bg-white dark:bg-slate-800 max-w-md w-full p-8 rounded-2xl shadow-2xl border border-slate-100 dark:border-slate-700 text-center space-y-6">
        <div>
          <span className="px-3 py-1 bg-blue-100 dark:bg-blue-950/40 text-blue-700 dark:text-blue-400 rounded-full text-xs font-bold">
            Active Study Session
          </span>
          <h3 className="text-xl font-bold text-slate-850 dark:text-slate-100 mt-3">
            {block.title}
          </h3>
          <p className="text-xs text-slate-500 dark:text-slate-400 mt-1 flex items-center justify-center space-x-1">
            <Clock size={12} />
            <span>Currently tracking actual study minutes</span>
          </p>
        </div>

        {/* Timer display */}
        <div className="py-8 bg-slate-50 dark:bg-slate-900/40 rounded-2xl border border-slate-100 dark:border-slate-800">
          <span className="text-6xl font-extrabold font-mono text-slate-800 dark:text-slate-100 tracking-wider">
            {String(minutes).padStart(2, '0')}:{String(seconds).padStart(2, '0')}
          </span>
          <div className="text-xs text-green-600 dark:text-green-400 mt-3 font-semibold flex items-center justify-center space-x-1">
            <CheckCircle size={14} />
            <span>{loggedMinutes} minutes logged to server</span>
          </div>
        </div>

        {/* Controls */}
        <div className="flex justify-center space-x-4">
          <button
            onClick={toggleTimer}
            className={`p-4 rounded-full text-white shadow-md transition-colors ${
              isActive ? 'bg-amber-500 hover:bg-amber-600' : 'bg-blue-600 hover:bg-blue-700'
            }`}
          >
            {isActive ? <Pause size={24} /> : <Play size={24} />}
          </button>

          <button
            onClick={resetTimer}
            className="p-4 bg-slate-100 hover:bg-slate-200 dark:bg-slate-700 dark:hover:bg-slate-600 text-slate-600 dark:text-slate-300 rounded-full shadow-sm transition-colors"
          >
            <RotateCcw size={24} />
          </button>
        </div>

        <button
          onClick={onClose}
          disabled={syncing}
          className="w-full py-2.5 bg-slate-100 hover:bg-slate-200 dark:bg-slate-700 dark:hover:bg-slate-600 text-slate-700 dark:text-slate-300 rounded-xl font-semibold transition-colors"
        >
          {syncing ? 'Saving Progress...' : 'Close & Stop'}
        </button>
      </div>
    </div>
  );
}
