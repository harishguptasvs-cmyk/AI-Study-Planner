import React, { useState, useEffect } from 'react';
import { Calendar, momentLocalizer } from 'react-big-calendar';
import moment from 'moment';
import { DragDropContext, Droppable, Draggable } from 'react-beautiful-dnd';
import { api } from '../context/AuthContext';
import { Download, Sliders, RefreshCw, Calendar as CalIcon, Grid } from 'lucide-react';
import 'react-big-calendar/lib/css/react-big-calendar.css';

const localizer = momentLocalizer(moment);

export default function CalendarView() {
  const [events, setEvents] = useState([]);
  const [blocks, setBlocks] = useState([]);
  const [exams, setExams] = useState([]);
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    setLoading(true);
    try {
      const blocksRes = await api.get('/study-blocks');
      const examsRes = await api.get('/exams');

      setBlocks(blocksRes.data);
      setExams(examsRes.data);

      // Format events for react-big-calendar
      const studyEvents = blocksRes.data.map((b) => ({
        id: `block-${b.id}`,
        title: b.title,
        start: new Date(b.startTime),
        end: new Date(b.endTime),
        allDay: false,
        resource: b,
      }));

      const examEvents = examsRes.data.map((e) => ({
        id: `exam-${e.id}`,
        title: `🔴 EXAM: ${e.subjectName}`,
        start: new Date(e.examDate + 'T09:00:00'),
        end: new Date(e.examDate + 'T12:00:00'),
        allDay: true,
        resource: e,
      }));

      setEvents([...studyEvents, ...examEvents]);
    } catch (err) {
      console.error('Failed to load calendar events', err);
    } finally {
      setLoading(false);
    }
  };

  const handleExportIcs = () => {
    // Redirect to backend .ics export url (downloads the file)
    window.open('/api/study-blocks/export/ics', '_blank');
  };

  // Drag and Drop reordering logic of today's study blocks
  const todayStr = new Date().toISOString().split('T')[0];
  const todayBlocks = blocks
    .filter((b) => b.startTime.startsWith(todayStr))
    .sort((a, b) => new Date(a.startTime) - new Date(b.startTime));

  const onDragEnd = async (result) => {
    if (!result.destination) return;

    const items = Array.from(todayBlocks);
    const [reorderedItem] = items.splice(result.source.index, 1);
    items.splice(result.destination.index, 0, reorderedItem);

    setSyncing(true);

    // Re-calculate the times sequentially starting at 9:00 AM today
    try {
      const today = new Date();
      for (let i = 0; i < items.length; i++) {
        const startHour = 9 + i;
        const blockStart = new Date(today.getFullYear(), today.getMonth(), today.getDate(), startHour, 0, 0);
        const blockEnd = new Date(today.getFullYear(), today.getMonth(), today.getDate(), startHour + 1, 0, 0);

        const formattedStart = blockStart.toISOString().substring(0, 19);
        const formattedEnd = blockEnd.toISOString().substring(0, 19);

        // Update block start and end times
        await api.put(`/study-blocks/${items[i].id}`, {
          startTime: formattedStart,
          endTime: formattedEnd,
        });
      }
      await fetchData();
    } catch (err) {
      console.error('Failed to save drag-and-drop updates', err);
    } finally {
      setSyncing(false);
    }
  };

  return (
    <div className="space-y-8 animate-fade-in">
      <div className="flex justify-between items-center">
        <div>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
            <CalIcon className="text-blue-500" />
            <span>Interactive Calendar Study Timeline</span>
          </h1>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Re-order generated blocks via drag-and-drop and sync to your external calendars
          </p>
        </div>

        <div className="flex space-x-3">
          <button
            onClick={fetchData}
            className="p-2.5 hover:bg-slate-100 dark:hover:bg-slate-800 text-slate-500 dark:text-slate-400 rounded-lg border border-slate-200 dark:border-slate-700 transition-colors"
            title="Refresh schedule"
          >
            <RefreshCw size={18} />
          </button>
          <button
            onClick={handleExportIcs}
            className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white font-semibold rounded-lg flex items-center space-x-2 transition-colors shadow-sm"
          >
            <Download size={16} />
            <span>Export to .ics</span>
          </button>
        </div>
      </div>

      {loading ? (
        <p className="text-center py-12 text-slate-500 text-sm">Loading calendar...</p>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">

          {/* Drag & Drop rearranging column */}
          <div className="bg-white dark:bg-slate-800 p-6 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm space-y-4">
            <div>
              <h3 className="font-bold text-slate-800 dark:text-slate-100 flex items-center space-x-2">
                <Grid size={18} className="text-blue-500" />
                <span>Today's Study Queue</span>
              </h3>
              <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">
                Drag and drop cards below to reorder today's sequential schedule.
              </p>
            </div>

            {syncing && (
              <div className="text-xs text-blue-600 dark:text-blue-400 font-semibold animate-pulse">
                Saving queue changes...
              </div>
            )}

            {todayBlocks.length === 0 ? (
              <p className="text-xs text-slate-400 text-center py-8">No study sessions scheduled for today.</p>
            ) : (
              <DragDropContext onDragEnd={onDragEnd}>
                <Droppable droppableId="study-blocks-queue">
                  {(provided) => (
                    <div
                      {...provided.droppableProps}
                      ref={provided.innerRef}
                      className="space-y-3"
                    >
                      {todayBlocks.map((b, index) => (
                        <Draggable key={String(b.id)} draggableId={String(b.id)} index={index}>
                          {(provided, snapshot) => (
                            <div
                              ref={provided.innerRef}
                              {...provided.draggableProps}
                              {...provided.dragHandleProps}
                              className={`p-3 rounded-xl border transition-all text-left shadow-sm ${
                                snapshot.isDragging
                                  ? 'bg-blue-50 dark:bg-blue-900/60 border-blue-500 ring-2 ring-blue-500/20'
                                  : 'bg-slate-50 dark:bg-slate-700/30 border-slate-200 dark:border-slate-700'
                              }`}
                            >
                              <span className="block font-semibold text-slate-800 dark:text-slate-100 text-xs">
                                {b.title}
                              </span>
                              <span className="text-[10px] text-slate-500 dark:text-slate-400 mt-1 block">
                                Slot: {b.startTime.split('T')[1].substring(0, 5)} - {b.endTime.split('T')[1].substring(0, 5)}
                              </span>
                            </div>
                          )}
                        </Draggable>
                      ))}
                      {provided.placeholder}
                    </div>
                  )}
                </Droppable>
              </DragDropContext>
            )}
          </div>

          {/* Calendar view column */}
          <div className="lg:col-span-3 min-h-[500px] h-[650px] bg-white dark:bg-slate-800 p-4 rounded-2xl border border-slate-150 dark:border-slate-700 shadow-sm">
            <Calendar
              localizer={localizer}
              events={events}
              startAccessor="start"
              endAccessor="end"
              defaultView="week"
              views={['month', 'week', 'day']}
              className="dark:text-slate-200"
            />
          </div>

        </div>
      )}
    </div>
  );
}
