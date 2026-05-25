import req from './request'

export const authApi = {
  login: data => req.post('/auth/login', data),
  register: data => req.post('/auth/register', data),
  info: () => req.get('/auth/info')
}

export const dashboardApi = {
  overview: () => req.get('/dashboard/overview'),
  teacher: id => req.get(`/dashboard/teacher/${id}`),
  student: id => req.get(`/dashboard/student/${id}`),
  supervisor: () => req.get('/dashboard/supervisor')
}

export const userApi = {
  students: () => req.get('/users/students'),
  teachers: () => req.get('/users/teachers'),
  list: role => req.get('/users/list', { params: { role } }),
  updateStatus: (id, status) => req.put(`/users/${id}/status`, { status }),
  resetPassword: (id, password) => req.put(`/users/${id}/password`, { password }),
  delete: id => req.delete(`/users/${id}`),
  addStudent: data => req.post('/users/student', data),
  updateStudent: (userId, data) => req.put(`/users/student/${userId}`, data),
  addTeacher: data => req.post('/users/teacher', data),
  updateTeacher: (userId, data) => req.put(`/users/teacher/${userId}`, data)
}

export const courseApi = {
  list: () => req.get('/courses'),
  detail: id => req.get(`/courses/${id}`),
  add: data => req.post('/courses', data),
  update: (id, data) => req.put(`/courses/${id}`, data),
  delete: id => req.delete(`/courses/${id}`),
  byTeacher: id => req.get(`/courses/teacher/${id}`),
  byStudent: id => req.get(`/courses/student/${id}`),
  electives: studentId => req.get(`/courses/electives/${studentId}`),
  enroll: (studentId, courseId) => req.post('/courses/enroll', { studentId, courseId, semester: '2025-2026-2' })
}

export const gradeApi = {
  byStudent: id => req.get(`/grades/student/${id}`),
  byCourse: id => req.get(`/grades/course/${id}`),
  courseStats: id => req.get(`/grades/course/${id}/stats`),
  add: data => req.post('/grades', data),
  update: (id, data) => req.put(`/grades/${id}`, data),
  ranking: () => req.get('/grades/ranking')
}

export const attendanceApi = {
  byStudent: id => req.get(`/attendance/student/${id}`),
  byCourse: id => req.get(`/attendance/course/${id}`),
  add: data => req.post('/attendance', data)
}

export const warningApi = {
  list: () => req.get('/warnings'),
  stats: () => req.get('/warnings/stats'),
  byStudent: id => req.get(`/warnings/student/${id}`),
  byTeacher: id => req.get(`/warnings/teacher/${id}`),
  handle: (id, data) => req.put(`/warnings/${id}/handle`, data),
  add: data => req.post('/warnings', data)
}

export const evaluationApi = {
  students: semester => req.get('/evaluation/students', { params: { semester } }),
  teachers: semester => req.get('/evaluation/teachers', { params: { semester } }),
  courses: semester => req.get('/evaluation/courses', { params: { semester } }),
  studentDetail: (id, semester) => req.get(`/evaluation/student/${id}`, { params: { semester } }),
  teacherDetail: (id, semester) => req.get(`/evaluation/teacher/${id}`, { params: { semester } }),
  courseDetail: (id, semester) => req.get(`/evaluation/course/${id}`, { params: { semester } }),
  computeStudent: id => req.post(`/evaluation/compute/student/${id}`),
  computeTeacher: id => req.post(`/evaluation/compute/teacher/${id}`),
  computeCourse: id => req.post(`/evaluation/compute/course/${id}`),
  computeAll: () => req.post('/evaluation/compute/all')
}

export const improvementApi = {
  list: (params) => req.get('/improvement', { params }),
  add: data => req.post('/improvement', data),
  updateStatus: (id, status) => req.put(`/improvement/${id}/status`, { status }),
  delete: id => req.delete(`/improvement/${id}`)
}

export const questionnaireApi = {
  forCourse: courseId => req.get(`/questionnaire/course/${courseId}`),
  check: (courseId, studentId) => req.get('/questionnaire/check', { params: { courseId, studentId } }),
  submit: data => req.post('/questionnaire/answer', data)
}

export const classApi = {
  list: () => req.get('/classes')
}
