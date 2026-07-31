import React, { useState, useEffect } from 'react';
import { api } from '../context/AuthContext';
import { ShieldAlert, Users, Award, Clock, RefreshCw } from 'lucide-react';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    setLoading(true);
    try {
      const res = await api.get('/admin/analytics');
      setStats(res.data);
    } catch (err) {
      console.error(err);
      setError('Access Denied or Failed to fetch admin metrics.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="space-y-8 animate-fade-in">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
            <ShieldAlert className="text-red-500" />
            <span>Admin Control Panel</span>
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Global administrative indicators and cumulative platform metrics
          </p>
        </div>

        <button
          onClick={fetchStats}
          className="p-2.5 hover:bg-slate-100 dark:hover:bg-slate-850 text-slate-500 dark:text-slate-400 rounded-lg border border-slate-200 dark:border-slate-700 transition-colors"
          title="Refresh metrics"
        >
          <RefreshCw size={18} />
        </button>
      </div>

      {loading ? (
        <p className="text-center py-12 text-slate-500">Loading admin metrics...</p>
      ) : error ? (
        <div className="p-4 bg-red-100 dark:bg-red-900/30 text-red-700 dark:text-red-400 text-sm rounded-lg">
          {error}
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">

          <div className="bg-white dark:bg-slate-800 p-6 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm flex items-center space-x-4">
            <div className="p-4 bg-blue-50 dark:bg-blue-950/40 text-blue-600 dark:text-blue-400 rounded-xl">
              <Users size={28} />
            </div>
            <div>
              <span className="text-xs text-slate-500 dark:text-slate-400 block font-medium">Total Registered Users</span>
              <span className="text-3xl font-extrabold text-slate-800 dark:text-slate-100 mt-1 block">
                {stats.totalActiveUsers}
              </span>
            </div>
          </div>

          <div className="bg-white dark:bg-slate-800 p-6 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm flex items-center space-x-4">
            <div className="p-4 bg-amber-50 dark:bg-amber-950/40 text-amber-600 dark:text-amber-400 rounded-xl">
              <Clock size={28} />
            </div>
            <div>
              <span className="text-xs text-slate-500 dark:text-slate-400 block font-medium">Avg Study Hours Configured</span>
              <span className="text-3xl font-extrabold text-slate-800 dark:text-slate-100 mt-1 block">
                {stats.averageStudyHoursConfigured.toFixed(1)} hrs
              </span>
            </div>
          </div>

          <div className="bg-white dark:bg-slate-800 p-6 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm flex items-center space-x-4">
            <div className="p-4 bg-green-50 dark:bg-green-950/40 text-green-600 dark:text-green-400 rounded-xl">
              <Award size={28} />
            </div>
            <div>
              <span className="text-xs text-slate-500 dark:text-slate-400 block font-medium">Avg Study Minutes Logged / User</span>
              <span className="text-3xl font-extrabold text-slate-800 dark:text-slate-100 mt-1 block">
                {stats.averageMinutesLoggedPerUser.toFixed(1)} mins
              </span>
            </div>
          </div>

        </div>
      )}
    </div>
  );
}
