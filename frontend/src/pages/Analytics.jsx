import React, { useState, useEffect } from 'react';
import { api } from '../context/AuthContext';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, BarChart, Bar } from 'recharts';
import { BarChart2, TrendingUp, Compass, Award } from 'lucide-react';

export default function Analytics() {
  const [subjects, setSubjects] = useState([]);
  const [blocks, setBlocks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAnalyticsData();
  }, []);

  const fetchAnalyticsData = async () => {
    try {
      const subjRes = await api.get('/subjects');
      const blocksRes = await api.get('/study-blocks');

      setSubjects(subjRes.data);
      setBlocks(blocksRes.data);
    } catch (err) {
      console.error('Failed to load analytics data', err);
    } finally {
      setLoading(false);
    }
  };

  // 1. Calculate Knowledge Growth Over Time (Logged study minutes per day per subject)
  const studyTimelineData = () => {
    const datesMap = {};

    // Last 7 days template
    for (let i = 6; i >= 0; i--) {
      const d = new Date();
      d.setDate(d.getDate() - i);
      const dateStr = d.toISOString().split('T')[0];
      datesMap[dateStr] = { date: dateStr };
      subjects.forEach(s => {
        datesMap[dateStr][s.name] = 0;
      });
    }

    // Accumulate actual minutes logged
    blocks.forEach(b => {
      const day = b.startTime.split('T')[0];
      if (datesMap[day] && datesMap[day][b.subjectName] !== undefined) {
        datesMap[day][b.subjectName] += b.minutesLogged;
      }
    });

    return Object.values(datesMap);
  };

  // 2. Average Confidence Rating per Subject (for star review chart)
  const confidenceData = subjects.map(s => {
    const subjectBlocks = blocks.filter(b => b.subjectId === s.id && b.confidenceRating !== null);
    const avgConfidence = subjectBlocks.length === 0
      ? 0
      : parseFloat((subjectBlocks.reduce((acc, b) => acc + b.confidenceRating, 0) / subjectBlocks.length).toFixed(1));

    return {
      name: s.name,
      'Avg Confidence': avgConfidence
    };
  });

  return (
    <div className="space-y-8 animate-fade-in">
      <div>
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
          <BarChart2 className="text-blue-500" />
          <span>Knowledge Growth & Analytics</span>
        </h1>
        <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
          Review your cumulative learning indicators and confidence ratings per subject
        </p>
      </div>

      {loading ? (
        <p className="text-center py-12 text-slate-500">Loading metrics...</p>
      ) : (
        <div className="space-y-8">
          {/* Main Charts Row */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">

            {/* Knowledge Growth Line Chart */}
            <div className="bg-white dark:bg-slate-800 p-6 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm space-y-4">
              <h3 className="font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
                <TrendingUp size={18} className="text-blue-500" />
                <span>Knowledge Growth (Logged Mins)</span>
              </h3>
              <div className="h-[300px]">
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={studyTimelineData()}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                    <XAxis dataKey="date" stroke="#94a3b8" fontSize={11} />
                    <YAxis stroke="#94a3b8" fontSize={11} />
                    <Tooltip />
                    <Legend />
                    {subjects.map((s, idx) => {
                      const colors = ['#3b82f6', '#10b981', '#8b5cf6', '#f59e0b', '#ec4899'];
                      return (
                        <Line
                          key={s.id}
                          type="monotone"
                          dataKey={s.name}
                          stroke={colors[idx % colors.length]}
                          strokeWidth={2}
                          activeDot={{ r: 8 }}
                        />
                      );
                    })}
                  </LineChart>
                </ResponsiveContainer>
              </div>
            </div>

            {/* Subject Confidence Levels */}
            <div className="bg-white dark:bg-slate-800 p-6 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm space-y-4">
              <h3 className="font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
                <Award size={18} className="text-green-500" />
                <span>Average Topic Confidence Level (1-5 Stars)</span>
              </h3>
              <div className="h-[300px]">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={confidenceData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                    <XAxis dataKey="name" stroke="#94a3b8" fontSize={11} />
                    <YAxis stroke="#94a3b8" fontSize={11} domain={[0, 5]} />
                    <Tooltip />
                    <Bar dataKey="Avg Confidence" fill="#10b981" radius={[4, 4, 0, 0]} barSize={40} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

          </div>

          {/* Detailed Syllabus Progress Breakdown */}
          <div className="bg-white dark:bg-slate-800 rounded-2xl p-6 border border-slate-150 dark:border-slate-700 shadow-sm space-y-6">
            <h3 className="text-lg font-bold text-slate-850 dark:text-slate-100 flex items-center space-x-2">
              <Compass className="text-purple-500" size={18} />
              <span>Syllabus Progress Breakdown</span>
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {subjects.map((subj) => {
                const total = subj.topics ? subj.topics.length : 0;
                const confident = subj.topics ? subj.topics.filter(t => t.confident).length : 0;
                const percent = total === 0 ? 0 : Math.round((confident / total) * 100);

                return (
                  <div
                    key={subj.id}
                    className="p-4 rounded-xl border border-slate-100 dark:border-slate-700/50 bg-slate-50 dark:bg-slate-700/20"
                  >
                    <div className="flex justify-between items-center mb-2">
                      <span className="font-semibold text-slate-800 dark:text-slate-100 text-sm">{subj.name}</span>
                      <span className="text-xs font-bold text-purple-600 dark:text-purple-400">{percent}%</span>
                    </div>
                    <div className="w-full bg-slate-200 dark:bg-slate-700 h-2 rounded-full overflow-hidden mb-2">
                      <div className="bg-purple-600 h-2 rounded-full" style={{ width: `${percent}%` }}></div>
                    </div>
                    <span className="text-[10px] text-slate-500 dark:text-slate-400">
                      {confident} of {total} topics mastered
                    </span>
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
