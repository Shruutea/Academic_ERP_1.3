import { useEffect, useState } from 'react';
import { fetchCourses, fetchRules, fetchMyProfile, saveMyCourses, getErrorInfo } from '../api';
import ErrorBox from '../components/ErrorBox';

export default function StudentCoursesPage() {
  const [courses, setCourses] = useState([]);
  const [rules, setRules] = useState({ minCourses: 4, maxCourses: 6 });
  const [profile, setProfile] = useState(null);
  const [selectedIds, setSelectedIds] = useState([]); // what the student has ticked right now
  const [savedIds, setSavedIds] = useState([]);       // what is saved in the database
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState('');

  useEffect(() => {
    loadData();
  }, []);

  async function loadData() {
    setLoading(true);
    setError(null);
    try {
      const [coursesRes, rulesRes, profileRes] = await Promise.all([fetchCourses(), fetchRules(), fetchMyProfile()]);
      setCourses(coursesRes.data);
      setRules(rulesRes.data);
      setProfile(profileRes.data);
      const ids = profileRes.data.selectedCourses.map((c) => c.id);
      setSelectedIds(ids);
      setSavedIds(ids);
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setLoading(false);
    }
  }

  // ---------- selection rules on the UI (backend checks them again) ----------

  function isSelected(id) {
    return selectedIds.includes(id);
  }

  // Full = no free seat, unless this student already holds one of the seats
  function isFull(course) {
    return course.enrolledCount >= course.capacity && !savedIds.includes(course.id);
  }

  function missingPrerequisites(course) {
    return course.prerequisites.filter((p) => !selectedIds.includes(p.id));
  }

  // Returns why a checkbox is disabled, or null if it can be ticked.
  function blockReason(course) {
    if (isSelected(course.id)) return null; // can always untick
    if (isFull(course)) return 'Course is full';
    const missing = missingPrerequisites(course);
    if (missing.length > 0) return 'Select ' + missing.map((p) => p.courseCode).join(', ') + ' first';
    if (selectedIds.length >= rules.maxCourses) return `Maximum ${rules.maxCourses} courses reached`;
    return null;
  }

  // Unticking a course also unticks every course that depends on it (directly or indirectly).
  function removeWithDependents(courseId, ids) {
    let result = ids.filter((id) => id !== courseId);
    courses.forEach((c) => {
      const dependsOnIt = c.prerequisites.some((p) => p.id === courseId);
      if (dependsOnIt && result.includes(c.id)) {
        result = removeWithDependents(c.id, result);
      }
    });
    return result;
  }

  function toggle(course) {
    setSuccess('');
    if (isSelected(course.id)) {
      setSelectedIds(removeWithDependents(course.id, selectedIds));
    } else if (!blockReason(course)) {
      setSelectedIds([...selectedIds, course.id]);
    }
  }

  async function handleSave() {
    setSaving(true);
    setError(null);
    setSuccess('');
    try {
      const res = await saveMyCourses(selectedIds);
      const ids = res.data.selectedCourses.map((c) => c.id);
      setProfile(res.data);
      setSavedIds(ids);
      setSelectedIds(ids);
      setSuccess('Your course selection has been saved.');
      const coursesRes = await fetchCourses(); // refresh seat counts
      setCourses(coursesRes.data);
    } catch (err) {
      setError(getErrorInfo(err));
    } finally {
      setSaving(false);
    }
  }

  // ---------- render ----------

  if (loading) return <p className="muted">Loading courses…</p>;

  const count = selectedIds.length;
  const countOk = count >= rules.minCourses && count <= rules.maxCourses;
  const totalCredits = courses.filter((c) => isSelected(c.id)).reduce((sum, c) => sum + c.credits, 0);
  const unchanged = count === savedIds.length && selectedIds.every((id) => savedIds.includes(id));

  return (
    <div>
      <div className="page-head">
        <div>
          <h2>Course Selection</h2>
          {profile && (
            <p className="muted">
              {profile.name} · {profile.rollNumber} · {profile.email}
            </p>
          )}
        </div>
      </div>

      <ErrorBox error={error} onClose={() => setError(null)} />
      {success && <div className="alert alert-success">{success}</div>}

      <div className="summary">
        <div>
          <span className={`count ${countOk ? 'ok' : 'bad'}`}>{count}</span> selected
          <span className="muted"> (choose {rules.minCourses}–{rules.maxCourses})</span>
        </div>
        <div>{totalCredits} credits</div>
        <div className="muted small">
          {count < rules.minCourses && `Select ${rules.minCourses - count} more course(s) to save.`}
          {countOk && (unchanged ? 'Saved.' : 'You have unsaved changes.')}
        </div>
        <button className="btn btn-primary" disabled={!countOk || saving || unchanged} onClick={handleSave}>
          {saving ? 'Saving…' : 'Save selection'}
        </button>
      </div>

      <table className="table">
        <thead>
          <tr>
            <th></th>
            <th>Code</th>
            <th>Course</th>
            <th>Professor</th>
            <th>Credits</th>
            <th>Prerequisites</th>
            <th>Seats</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {courses.map((course) => {
            const selected = isSelected(course.id);
            const reason = blockReason(course);
            return (
              <tr key={course.id} className={selected ? 'row-selected' : reason ? 'row-blocked' : ''}>
                <td>
                  <input
                    type="checkbox"
                    checked={selected}
                    disabled={!selected && !!reason}
                    onChange={() => toggle(course)}
                    aria-label={`Select ${course.courseCode}`}
                  />
                </td>
                <td className="mono">{course.courseCode}</td>
                <td>
                  <div>{course.name}</div>
                  <div className="muted small">{course.description}</div>
                </td>
                <td>{course.facultyName}</td>
                <td>{course.credits}</td>
                <td>
                  {course.prerequisites.length === 0 ? (
                    <span className="muted">None</span>
                  ) : (
                    course.prerequisites.map((p) => (
                      <span key={p.id} className={`chip ${isSelected(p.id) ? 'chip-ok' : ''}`} title={p.name}>
                        {p.courseCode}
                      </span>
                    ))
                  )}
                </td>
                <td>{course.enrolledCount}/{course.capacity}</td>
                <td className="small">
                  {selected ? <span className="ok-text">Selected</span> : reason ? <span className="muted">{reason}</span> : 'Available'}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
