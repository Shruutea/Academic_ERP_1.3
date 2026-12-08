import { useEffect, useState } from 'react';
import {
  fetchCourses,
  fetchAllStudents,
  fetchStudentsInCourse,
  fetchStudentSelection,
  resetStudentSelection,
  getErrorInfo,
} from '../api';
import ErrorBox from '../components/ErrorBox';

export default function AdminPage() {
  const [tab, setTab] = useState('courses');
  const [courses, setCourses] = useState([]);
  const [students, setStudents] = useState([]);
  const [detail, setDetail] = useState(null); // right-hand panel: course's students OR student's courses
  const [error, setError] = useState(null);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadAll();
  }, []);

  async function loadAll() {
    setLoading(true);
    setError(null);
    try {
      const [c, s] = await Promise.all([fetchCourses(), fetchAllStudents()]);
      setCourses(c.data);
      setStudents(s.data);
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setLoading(false);
    }
  }

  async function showCourseStudents(course) {
    setError(null);
    try {
      const res = await fetchStudentsInCourse(course.id);
      setDetail({ type: 'course', title: `${course.courseCode} · ${course.name}`, rows: res.data });
    } catch (err) {
      setError(getErrorInfo(err));
    }
  }

  async function showStudentCourses(student) {
    setError(null);
    try {
      const res = await fetchStudentSelection(student.id);
      setDetail({ type: 'student', title: `${student.rollNumber} · ${student.name}`, data: res.data });
    } catch (err) {
      setError(getErrorInfo(err));
    }
  }

  async function handleReset(student) {
    if (!window.confirm(`Clear all course selections of ${student.name}?`)) return;
    setError(null);
    try {
      await resetStudentSelection(student.id);
      setMessage(`Selection of ${student.name} was reset.`);
      setDetail(null);
      await loadAll();
    } catch (err) {
      setError(getErrorInfo(err));
    }
  }

  if (loading) return <p className="muted">Loading…</p>;

  return (
    <div>
      <div className="page-head">
        <h2>Admin · Course Selection Overview</h2>
      </div>

      <ErrorBox error={error} onClose={() => setError(null)} />
      {message && <div className="alert alert-success">{message}</div>}

      <div className="tabs">
        <button className={tab === 'courses' ? 'active' : ''} onClick={() => { setTab('courses'); setDetail(null); }}>
          Courses
        </button>
        <button className={tab === 'students' ? 'active' : ''} onClick={() => { setTab('students'); setDetail(null); }}>
          Students
        </button>
      </div>

      <div className="split">
        <div className="split-main">
          {tab === 'courses' ? (
            <table className="table">
              <thead>
                <tr>
                  <th>Code</th><th>Course</th><th>Professor</th><th>Credits</th><th>Prerequisites</th><th>Seats</th><th></th>
                </tr>
              </thead>
              <tbody>
                {courses.map((c) => (
                  <tr key={c.id}>
                    <td className="mono">{c.courseCode}</td>
                    <td>{c.name}</td>
                    <td>{c.facultyName}</td>
                    <td>{c.credits}</td>
                    <td>{c.prerequisites.length === 0 ? <span className="muted">None</span> : c.prerequisites.map((p) => p.courseCode).join(', ')}</td>
                    <td className={c.enrolledCount >= c.capacity ? 'bad-text' : ''}>{c.enrolledCount}/{c.capacity}</td>
                    <td><button className="btn btn-light" onClick={() => showCourseStudents(c)}>Students</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <table className="table">
              <thead>
                <tr>
                  <th>Roll No.</th><th>Name</th><th>Email</th><th>Courses</th><th>Status</th><th></th>
                </tr>
              </thead>
              <tbody>
                {students.map((s) => (
                  <tr key={s.id}>
                    <td className="mono">{s.rollNumber}</td>
                    <td>{s.name}</td>
                    <td className="small">{s.email}</td>
                    <td>{s.selectedCount}</td>
                    <td><span className={`status status-${s.status.toLowerCase()}`}>{s.status}</span></td>
                    <td className="actions">
                      <button className="btn btn-light" onClick={() => showStudentCourses(s)}>View</button>
                      <button className="btn btn-danger" disabled={s.selectedCount === 0} onClick={() => handleReset(s)}>Reset</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {detail && (
          <aside className="split-side">
            <div className="side-head">
              <strong>{detail.title}</strong>
              <button className="close" onClick={() => setDetail(null)} aria-label="Close">×</button>
            </div>

            {detail.type === 'course' && (
              detail.rows.length === 0 ? <p className="muted">No students have selected this course.</p> : (
                <ul className="plain-list">
                  {detail.rows.map((s) => (
                    <li key={s.id}><span className="mono">{s.rollNumber}</span> {s.name}</li>
                  ))}
                </ul>
              )
            )}

            {detail.type === 'student' && (
              detail.data.selectedCourses.length === 0 ? <p className="muted">No courses selected yet.</p> : (
                <>
                  <ul className="plain-list">
                    {detail.data.selectedCourses.map((c) => (
                      <li key={c.id}><span className="mono">{c.courseCode}</span> {c.name} <span className="muted">({c.credits} cr)</span></li>
                    ))}
                  </ul>
                  <p className="muted small">Total: {detail.data.totalCredits} credits</p>
                </>
              )
            )}
          </aside>
        )}
      </div>
    </div>
  );
}
