import React, { useState, useEffect } from 'react';
import { api } from '../context/AuthContext';
import { Plus, Trash2, Check, BookOpen, AlertCircle, Percent, Sliders } from 'lucide-react';

export default function SubjectsConfig() {
  const [subjects, setSubjects] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Form states
  const [name, setName] = useState('');
  const [difficulty, setDifficulty] = useState(3);
  const [topicsInput, setTopicsInput] = useState('');

  useEffect(() => {
    fetchSubjects();
  }, []);

  const fetchSubjects = async () => {
    setLoading(true);
    try {
      const res = await api.get('/subjects');
      setSubjects(res.data);
    } catch (err) {
      console.error(err);
      setError('Failed to fetch subjects');
    } finally {
      setLoading(false);
    }
  };

  const handleAddSubject = async (e) => {
    e.preventDefault();
    setError('');
    if (!name.trim()) return;

    // Split topicsInput by comma or newline
    const topicNames = topicsInput
      .split(/[\n,]+/)
      .map((t) => t.trim())
      .filter((t) => t.length > 0);

    const payload = {
      name: name.trim(),
      initialDifficulty: parseInt(difficulty),
      topics: topicNames.map((tName) => ({
        name: tName,
        difficultyWeight: 1.0,
        confident: false,
      })),
    };

    try {
      await api.post('/subjects', payload);
      setName('');
      setDifficulty(3);
      setTopicsInput('');
      fetchSubjects();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save subject');
    }
  };

  const handleDeleteSubject = async (id) => {
    try {
      await api.delete(`/subjects/${id}`);
      fetchSubjects();
    } catch (err) {
      console.error(err);
    }
  };

  const handleToggleTopicConfidence = async (topicId, currentConfident) => {
    try {
      await api.patch(`/subjects/topics/${topicId}/confidence?isConfident=${!currentConfident}`);
      // Fast state reload
      fetchSubjects();
    } catch (err) {
      console.error('Failed to toggle topic confidence', err);
    }
  };

  // Calculate Syllabus Coverage statistics
  let totalTopicsCount = 0;
  let confidentTopicsCount = 0;

  subjects.forEach((s) => {
    if (s.topics) {
      s.topics.forEach((t) => {
        totalTopicsCount++;
        if (t.confident) {
          confidentTopicsCount++;
        }
      });
    }
  });

  const coveragePercent =
    totalTopicsCount === 0 ? 0 : Math.round((confidentTopicsCount / totalTopicsCount) * 100);

  return (
    <div className="space-y-8 animate-fade-in">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100">
            Subjects & Syllabus Configuration
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Configure subjects, weight indicators, and master topics
          </p>
        </div>
      </div>

      {/* Syllabus Coverage Dashboard card */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 flex items-center space-x-4">
          <div className="p-3 bg-blue-50 dark:bg-blue-950/40 text-blue-600 dark:text-blue-400 rounded-xl">
            <BookOpen size={24} />
          </div>
          <div>
            <span className="text-xs text-slate-500 dark:text-slate-400 block font-medium">Total Subjects</span>
            <span className="text-2xl font-extrabold text-slate-800 dark:text-slate-100">{subjects.length}</span>
          </div>
        </div>

        <div className="bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 flex items-center space-x-4">
          <div className="p-3 bg-green-50 dark:bg-green-950/40 text-green-600 dark:text-green-400 rounded-xl">
            <Check size={24} />
          </div>
          <div>
            <span className="text-xs text-slate-500 dark:text-slate-400 block font-medium">Confident Topics</span>
            <span className="text-2xl font-extrabold text-slate-800 dark:text-slate-100">
              {confidentTopicsCount} / {totalTopicsCount}
            </span>
          </div>
        </div>

        <div className="bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 flex items-center space-x-4">
          <div className="p-3 bg-purple-50 dark:bg-purple-950/40 text-purple-600 dark:text-purple-400 rounded-xl">
            <Percent size={24} />
          </div>
          <div className="flex-1">
            <span className="text-xs text-slate-500 dark:text-slate-400 block font-medium">Syllabus Coverage</span>
            <div className="flex items-center space-x-2 mt-1">
              <span className="text-2xl font-extrabold text-slate-800 dark:text-slate-100">{coveragePercent}%</span>
              <div className="flex-1 bg-slate-100 dark:bg-slate-700 h-2.5 rounded-full overflow-hidden">
                <div
                  className="bg-purple-600 h-2.5 rounded-full transition-all duration-300"
                  style={{ width: `${coveragePercent}%` }}
                ></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Form to configure new subject */}
        <div className="bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 h-fit">
          <h2 className="text-lg font-bold text-slate-850 dark:text-slate-100 mb-4 flex items-center space-x-2">
            <Sliders className="text-blue-500" size={18} />
            <span>Add New Subject</span>
          </h2>

          {error && (
            <div className="mb-4 p-3 bg-red-100 dark:bg-red-900/30 text-red-700 dark:text-red-400 text-xs rounded-lg">
              {error}
            </div>
          )}

          <form onSubmit={handleAddSubject} className="space-y-6">
            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
                Subject Name
              </label>
              <input
                type="text"
                required
                value={name}
                onChange={(e) => setName(e.target.value)}
                placeholder="e.g. Calculus, Economics"
                className="w-full px-3 py-2 border border-slate-300 dark:border-slate-600 rounded-lg bg-slate-50 dark:bg-slate-700 text-slate-900 dark:text-slate-100"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2 flex justify-between">
                <span>Initial Difficulty Slider</span>
                <span className="font-bold text-blue-600 dark:text-blue-400">{difficulty}/5</span>
              </label>
              <input
                type="range"
                min="1"
                max="5"
                value={difficulty}
                onChange={(e) => setDifficulty(e.target.value)}
                className="w-full accent-blue-600 cursor-pointer h-2 bg-slate-200 dark:bg-slate-700 rounded-lg"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
                Syllabus Topics (One per line or comma-separated)
              </label>
              <textarea
                value={topicsInput}
                onChange={(e) => setTopicsInput(e.target.value)}
                rows="4"
                placeholder="e.g. Derivatives, Integrals, Limits"
                className="w-full px-3 py-2 border border-slate-300 dark:border-slate-600 rounded-lg bg-slate-50 dark:bg-slate-700 text-slate-900 dark:text-slate-100"
              />
            </div>

            <button
              type="submit"
              className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg flex items-center justify-center space-x-2 transition-colors"
            >
              <Plus size={16} />
              <span>Add Subject</span>
            </button>
          </form>
        </div>

        {/* List of configured subjects */}
        <div className="lg:col-span-2 space-y-6">
          <h2 className="text-lg font-bold text-slate-800 dark:text-slate-100">Your Subjects</h2>

          {loading ? (
            <p className="text-slate-500 text-sm">Loading subjects...</p>
          ) : subjects.length === 0 ? (
            <div className="p-8 text-center bg-white dark:bg-slate-800 border border-slate-150 dark:border-slate-700 rounded-2xl">
              <AlertCircle className="mx-auto text-slate-400 mb-3" size={32} />
              <p className="text-slate-500 text-sm">No subjects configured yet. Add your first subject to get started!</p>
            </div>
          ) : (
            <div className="space-y-6">
              {subjects.map((subj) => (
                <div
                  key={subj.id}
                  className="bg-white dark:bg-slate-800 rounded-2xl p-6 shadow-sm border border-slate-150 dark:border-slate-700 space-y-4"
                >
                  <div className="flex justify-between items-start border-b border-slate-100 dark:border-slate-700/50 pb-3">
                    <div>
                      <h3 className="font-extrabold text-slate-800 dark:text-slate-100 text-base flex items-center space-x-2">
                        <span>{subj.name}</span>
                        <span className="text-xs px-2 py-0.5 bg-slate-100 dark:bg-slate-700 text-slate-600 dark:text-slate-300 rounded font-normal">
                          Diff: {subj.initialDifficulty}/5
                        </span>
                      </h3>
                    </div>
                    <button
                      onClick={() => handleDeleteSubject(subj.id)}
                      className="p-1.5 text-slate-400 hover:text-red-500 dark:hover:text-red-400 hover:bg-slate-50 dark:hover:bg-slate-700/50 rounded-lg transition-colors"
                      title="Delete Subject"
                    >
                      <Trash2 size={16} />
                    </button>
                  </div>

                  {/* Topics rendering list */}
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                    {subj.topics && subj.topics.length > 0 ? (
                      subj.topics.map((t) => (
                        <div
                          key={t.id}
                          onClick={() => handleToggleTopicConfidence(t.id, t.confident)}
                          className={`p-3 border rounded-xl flex items-center justify-between cursor-pointer transition-all ${
                            t.confident
                              ? 'bg-green-50/55 dark:bg-green-950/10 border-green-200 dark:border-green-800/60'
                              : 'bg-slate-50/30 dark:bg-slate-700/20 border-slate-200 dark:border-slate-700/60'
                          }`}
                        >
                          <span
                            className={`text-sm ${
                              t.confident
                                ? 'text-green-800 dark:text-green-400 font-semibold'
                                : 'text-slate-700 dark:text-slate-300'
                            }`}
                          >
                            {t.name}
                          </span>
                          <button
                            className={`p-1 rounded-full border transition-all ${
                              t.confident
                                ? 'bg-green-500 border-green-500 text-white'
                                : 'border-slate-300 dark:border-slate-600 hover:bg-slate-100 dark:hover:bg-slate-700 text-transparent'
                            }`}
                          >
                            <Check size={12} />
                          </button>
                        </div>
                      ))
                    ) : (
                      <p className="text-xs text-slate-500 dark:text-slate-400 col-span-2">
                        No syllabus topics added.
                      </p>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
