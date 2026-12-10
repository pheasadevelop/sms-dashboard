export const useSchoolApi = () => {
  const config = useRuntimeConfig()
  const base = config.public.apiBase
  return {
    getSummary: () => $fetch<any>(`${base}/dashboard/summary`),
    getManagement: () => $fetch<any>(`${base}/dashboard/management`),
    getSubjectTasks: () => $fetch<any[]>(`${base}/dashboard/subject-tasks`),
    getStudents: () => $fetch<any[]>(`${base}/students`),
    createStudent: (payload: any) => $fetch<any>(`${base}/students`, { method: 'POST', body: payload }),
    updateStudent: (id: number, payload: any) => $fetch<any>(`${base}/students/${id}`, { method: 'PUT', body: payload }),
    deleteStudent: (id: number) => $fetch<void>(`${base}/students/${id}`, { method: 'DELETE' }),
    getTeachers: () => $fetch<any[]>(`${base}/teachers`),
    getCourses: () => $fetch<any[]>(`${base}/courses`)
  }
}
