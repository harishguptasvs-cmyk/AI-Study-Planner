import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Calendar, BookOpen, Clock, AlertCircle } from 'lucide-react';

export default function PublicTimeline({ userId }) {
  const [blocks, setBlocks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchTimeline();
  }, [userId]);

  const fetchTimeline = async () => {
    setLoading(true);
    try {
      const res = await axios.get(`/api/public/timeline/${userId}`);
      setBlocks(res.data);
    } catch (err) {
      console.error(err);
      setError('Failed to load this student schedule timeline. Ensure the user ID is correct.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 transition-colors duration-200 p-6 md:p-12 flex flex-col items-center">
      <div className="max-w-3xl w-full space-y-8">

        {/* Header */}
        <div className="text-center space-y-2">
          <span className="px-3 py-1 bg-blue-100 dark:bg-blue-950/40 text-blue-700 dark:text-blue-400 rounded-full text-xs font-bold uppercase tracking-wider">
            Shared Study Timeline
          </span>
          <h1 className="text-3xl font-extrabold text-slate-800 dark:text-slate-100">
            Student Timetable View
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400 max-w-md mx-auto">
            This is a real-time, read-only preview of generated adaptive study schedules.
          </p>
        </div>

        {loading ? (
          <p className="text-center text-slate-500">Loading shared schedule...</p>
        ) : error ? (
          <div className="p-6 bg-red-50 dark:bg-red-950/20 text-red-700 dark:text-red-400 rounded-xl border border-red-200 text-center flex flex-col items-center space-y-2">
            <AlertCircle size={28} />
            <p className="text-sm font-semibold">{error}</p>
          </div>
        ) : blocks.length === 0 ? (
          <div className="p-8 bg-white dark:bg-slate-800 rounded-2xl border text-center shadow-sm">
            <p className="text-slate-500">No active study blocks scheduled for this user.</p>
          </div>
        ) : (
          <div className="space-y-4">
            {blocks.map((block) => (
              <div
                key={block.id}
                className="p-5 bg-white dark:bg-slate-800 border border-slate-150 dark:border-slate-700 rounded-2xl shadow-sm flex items-center justify-between hover:shadow-md transition-shadow"
              >
                <div className="space-y-2">
                  <div className="flex items-center space-x-2">
                    <h3 className="font-bold text-slate-800 dark:text-slate-100 text-sm md:text-base">
                      {block.title}
                    </h3>
                    {block.isReview && (
                      <span className="px-2 py-0.5 bg-indigo-100 dark:bg-indigo-900/40 text-indigo-700 dark:text-indigo-400 rounded text-[9px] font-bold">
                        Review
                      </span>
                    )}
                  </div>

                  <div className="flex items-center space-x-4 text-xs text-slate-500 dark:text-slate-400">
                    <span className="flex items-center space-x-1">
                      <Calendar size={12} />
                      <span>{block.startTime.split('T')[0]}</span>
                    </span>
                    <span className="flex items-center space-x-1">
                      <Clock size={12} />
                      <span>
                        {block.startTime.split('T')[1].substring(0, 5)} - {block.endTime.split('T')[1].substring(0, 5)}
                      </span>
                    </span>
                  </div>
                </div>

                <div className="text-right">
                  <span className="text-xs font-bold px-2.5 py-1 bg-slate-100 dark:bg-slate-700 text-slate-600 dark:text-slate-300 rounded-full">
                    {block.minutesLogged} mins logged
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
