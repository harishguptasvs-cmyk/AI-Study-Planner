import React, { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { Sun, Moon, LogOut, Settings, Calendar, BookOpen, BarChart2, ShieldAlert, Clock, Bell, Share2 } from 'lucide-react';

export default function Navbar({ currentTab, setCurrentTab }) {
  const { user, logout, updateProfile } = useAuth();
  const { darkMode, toggleDarkMode } = useTheme();
  const [showSettings, setShowSettings] = useState(false);
  const [showNotifications, setShowNotifications] = useState(false);
  const [hours, setHours] = useState(user ? user.dailyStudyHours : 4);
  const [copiedLink, setCopiedLink] = useState(false);

  const handleSaveSettings = async (e) => {
    e.preventDefault();
    try {
      await updateProfile(parseInt(hours), darkMode);
      setShowSettings(false);
    } catch (err) {
      console.error('Failed to update profile settings', err);
    }
  };

  const handleShareLink = () => {
    if (!user) return;
    const shareUrl = `${window.location.origin}/public/timeline/${user.id || 1}`;
    navigator.clipboard.writeText(shareUrl);
    setCopiedLink(true);
    setTimeout(() => setCopiedLink(false), 3000);
  };

  const menuItems = [
    { id: 'dashboard', label: 'Dashboard', icon: Clock },
    { id: 'calendar', label: 'Calendar', icon: Calendar },
    { id: 'subjects', label: 'Subjects', icon: BookOpen },
    { id: 'analytics', label: 'Analytics', icon: BarChart2 },
  ];

  if (user && user.role === 'ADMIN') {
    menuItems.push({ id: 'admin', label: 'Admin Panel', icon: ShieldAlert });
  }

  return (
    <nav className="bg-white dark:bg-slate-800 border-b border-slate-200 dark:border-slate-700 transition-colors duration-200 shadow-sm">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          {/* Logo & Tabs */}
          <div className="flex space-x-8">
            <div className="flex-shrink-0 flex items-center">
              <span className="text-xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent dark:from-blue-400 dark:to-indigo-400">
                AI Study Planner
              </span>
            </div>
            <div className="hidden md:flex space-x-4 items-center">
              {menuItems.map((item) => {
                const Icon = item.icon;
                return (
                  <button
                    key={item.id}
                    onClick={() => setCurrentTab(item.id)}
                    className={`flex items-center space-x-2 px-3 py-2 rounded-lg text-sm font-medium transition-colors ${
                      currentTab === item.id
                        ? 'bg-blue-50 dark:bg-blue-900/40 text-blue-600 dark:text-blue-400'
                        : 'text-slate-600 dark:text-slate-300 hover:bg-slate-50 dark:hover:bg-slate-700/50'
                    }`}
                  >
                    <Icon size={16} />
                    <span>{item.label}</span>
                  </button>
                );
              })}
            </div>
          </div>

          {/* User Controls */}
          <div className="flex items-center space-x-4">
            {/* Share public timetable button */}
            <button
              onClick={handleShareLink}
              title="Copy read-only shareable timeline link"
              className="p-2 text-slate-500 hover:text-blue-600 dark:text-slate-400 dark:hover:text-blue-400 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors"
            >
              <Share2 size={20} />
              {copiedLink && (
                <span className="absolute mt-8 -ml-12 px-2 py-1 bg-slate-800 text-white text-xs rounded shadow-lg">
                  Link Copied!
                </span>
              )}
            </button>

            {/* Notifications panel dropdown trigger */}
            <button
              onClick={() => setShowNotifications(!showNotifications)}
              className="p-2 text-slate-500 hover:text-blue-600 dark:text-slate-400 dark:hover:text-blue-400 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors relative"
            >
              <Bell size={20} />
              <span className="absolute top-1 right-1 block h-2.5 w-2.5 rounded-full bg-red-500 ring-2 ring-white dark:ring-slate-800"></span>
            </button>

            {/* Dark Mode toggle */}
            <button
              onClick={toggleDarkMode}
              className="p-2 text-slate-500 hover:text-blue-600 dark:text-slate-400 dark:hover:text-blue-400 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors"
            >
              {darkMode ? <Sun size={20} /> : <Moon size={20} />}
            </button>

            {/* Settings */}
            <button
              onClick={() => setShowSettings(true)}
              className="p-2 text-slate-500 hover:text-blue-600 dark:text-slate-400 dark:hover:text-blue-400 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors"
            >
              <Settings size={20} />
            </button>

            {/* Logout */}
            <button
              onClick={logout}
              className="p-2 text-slate-500 hover:text-red-600 dark:text-slate-400 dark:hover:text-red-400 rounded-lg hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors"
            >
              <LogOut size={20} />
            </button>
          </div>
        </div>
      </div>

      {/* Notifications overlay panel dropdown */}
      {showNotifications && (
        <div className="absolute right-4 mt-2 w-80 bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl shadow-xl z-50 p-4">
          <h3 className="text-sm font-semibold text-slate-800 dark:text-slate-100 mb-3 border-b pb-2">
            System Notifications
          </h3>
          <div className="space-y-3">
            <div className="text-xs text-slate-600 dark:text-slate-300">
              <span className="font-bold text-blue-500">Study Reminder:</span> Your scheduled block starts in 10 minutes. Grab a glass of water!
            </div>
            <div className="text-xs text-slate-600 dark:text-slate-300">
              <span className="font-bold text-indigo-500">Scheduling System:</span> Nightly adaptive algorithms synchronized confidence levels.
            </div>
          </div>
        </div>
      )}

      {/* Settings Modal */}
      {showSettings && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 animate-fade-in">
          <div className="bg-white dark:bg-slate-800 max-w-sm w-full p-6 rounded-xl shadow-2xl border border-slate-100 dark:border-slate-700">
            <h3 className="text-lg font-bold text-slate-850 dark:text-slate-100 mb-4">
              Profile & Preferences
            </h3>
            <form onSubmit={handleSaveSettings} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
                  Daily Available Study Hours
                </label>
                <input
                  type="number"
                  min="1"
                  max="24"
                  value={hours}
                  onChange={(e) => setHours(e.target.value)}
                  className="w-full px-3 py-2 border border-slate-300 dark:border-slate-600 rounded-lg bg-slate-50 dark:bg-slate-700 text-slate-900 dark:text-slate-100"
                />
              </div>

              <div className="flex justify-end space-x-3 pt-4">
                <button
                  type="button"
                  onClick={() => setShowSettings(false)}
                  className="px-4 py-2 border border-slate-300 dark:border-slate-600 rounded-lg text-slate-700 dark:text-slate-300 hover:bg-slate-50"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg font-semibold"
                >
                  Save Changes
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </nav>
  );
}
