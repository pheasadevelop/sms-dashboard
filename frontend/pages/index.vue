<script setup lang="ts">
import { computed, nextTick, onMounted, ref } from 'vue'
import { Chart, registerables } from 'chart.js'
import {
  LayoutDashboard, GraduationCap, Award, UsersRound, CalendarDays,
  NotebookText, Settings, Bell, Mail, ChevronDown, ChevronLeft,
  ChevronRight, Sun, Moon, Menu, Presentation, UserRound, HandCoins,
  Plus, Search, Trash2, X
} from 'lucide-vue-next'
import {useSchoolApi} from "../composables/useSchoolApi";

Chart.register(...registerables)

const api = useSchoolApi()
const activePage = ref('Dashboard')
const sidebarOpen = ref(false)
const dark = ref(false)
const loading = ref(true)
const errorMessage = ref('')
const summary = ref<any>({ students: 0, teachers: 0, privateTeachers: 0, totalRevenue: 0, recentStudents: [] })
const students = ref<any[]>([])
const teachers = ref<any[]>([])
const courses = ref<any[]>([])
const management = ref<any>(null)
const subjectTasks = ref<any[]>([])
const search = ref('')
const showStudentModal = ref(false)
const saving = ref(false)
const formError = ref('')
const studentForm = ref({
  studentCode: '', firstName: '', lastName: '', gender: 'MALE',
  email: '', className: 'Grade 6', status: 'ACTIVE', dateOfBirth: ''
})
const monthDate = ref(new Date(2020, 0, 1))
const monthLabel = computed(() => monthDate.value.toLocaleDateString('en-US', { month: 'long', year: 'numeric' }))
const filteredStudents = computed(() => students.value.filter(s =>
  `${s.firstName} ${s.lastName} ${s.studentCode} ${s.className}`.toLowerCase().includes(search.value.toLowerCase())
))
const calendarCells = computed(() => {
  const year = monthDate.value.getFullYear()
  const month = monthDate.value.getMonth()
  const first = new Date(year, month, 1).getDay()
  const count = new Date(year, month + 1, 0).getDate()
  const prevCount = new Date(year, month, 0).getDate()
  return Array.from({ length: 42 }, (_, i) => {
    if (i < first) return { day: prevCount - first + i + 1, muted: true, key: `p${i}` }
    if (i >= first + count) return { day: i - first - count + 1, muted: true, key: `n${i}` }
    return { day: i - first + 1, muted: false, key: `d${i}` }
  })
})

let managementChart: Chart | null = null
let genderChart: Chart | null = null
let subjectChart: Chart | null = null

async function loadData() {
  loading.value = true
  errorMessage.value = ''
  try {
    const [s, st, t, c, m, tasks] = await Promise.all([
      api.getSummary(), api.getStudents(), api.getTeachers(),
      api.getCourses(), api.getManagement(), api.getSubjectTasks()
    ])
    summary.value = s
    students.value = st
    teachers.value = t
    courses.value = c
    management.value = m
    subjectTasks.value = tasks
    await nextTick()
    renderCharts()
  } catch (error: any) {
    errorMessage.value = 'Could not connect to the API. Start PostgreSQL and Spring Boot, then refresh this page.'
    console.error(error)
  } finally {
    loading.value = false
  }
}

function destroyCharts() {
  managementChart?.destroy()
  genderChart?.destroy()
  subjectChart?.destroy()
  managementChart = genderChart = subjectChart = null
}

function renderCharts() {
  if (!process.client || !management.value) return
  destroyCharts()
  const grid = '#edf0f4'
  managementChart = new Chart('managementChart', {
    type: 'line',
    data: {
      labels: management.value.labels,
      datasets: [
        { label: 'Present', data: management.value.present, borderColor: '#fb9a55', backgroundColor: 'rgba(251,154,85,.15)', fill: true, tension: .45, pointRadius: 4, pointBackgroundColor: '#fb9a55', borderWidth: 2 },
        { label: 'Absent', data: management.value.absent, borderColor: '#08b4cb', tension: .45, pointRadius: 0, borderWidth: 1 },
        { label: 'Earning', data: management.value.earning, borderColor: '#c9c6df', tension: .45, pointRadius: 0, borderWidth: 1 }
      ]
    },
    options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: {
      y: { min: 0, max: 120, ticks: { stepSize: 20, font: { size: 9 } }, grid: { color: grid, borderDash: [2, 3] } },
      x: { ticks: { font: { size: 9 } }, grid: { color: grid, borderDash: [2, 3] } }
    } }
  })
  genderChart = new Chart('genderChart', {
    type: 'doughnut',
    data: { labels: ['Male', 'Female', 'Other'], datasets: [{ data: [60, 35, 5], backgroundColor: ['#fb9a55', '#08b4cb', '#d9dadd'], borderWidth: 0 }] },
    options: { responsive: true, maintainAspectRatio: false, cutout: '72%', plugins: { legend: { display: false } } }
  })
  subjectChart = new Chart('subjectChart', {
    type: 'bar',
    data: { labels: subjectTasks.value.map(x => x.subject), datasets: [{ data: subjectTasks.value.map(x => x.score), backgroundColor: ['#fb9a55', '#8177dc', '#08b4cb', '#4b5b9c', '#e2e2e2'], borderRadius: 3, barThickness: 22 }] },
    options: { indexAxis: 'y', responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } }, scales: {
      x: { min: 0, max: 100, grid: { color: grid }, ticks: { font: { size: 8 }, callback: (v: any) => `${v}%` } },
      y: { grid: { display: false }, ticks: { font: { size: 9 } } }
    } }
  })
}

function changePage(page: string) {
  activePage.value = page
  sidebarOpen.value = false
}

function changeMonth(amount: number) {
  monthDate.value = new Date(monthDate.value.getFullYear(), monthDate.value.getMonth() + amount, 1)
}

function openAddStudent() {
  formError.value = ''
  studentForm.value = { studentCode: '', firstName: '', lastName: '', gender: 'MALE', email: '', className: 'Grade 6', status: 'ACTIVE', dateOfBirth: '' }
  showStudentModal.value = true
}

async function saveStudent() {
  formError.value = ''
  saving.value = true
  try {
    await api.createStudent({ ...studentForm.value, dateOfBirth: studentForm.value.dateOfBirth || null })
    showStudentModal.value = false
    await loadData()
  } catch (error: any) {
    formError.value = error?.data?.detail || 'Unable to save student. Check required fields and unique student code.'
  } finally {
    saving.value = false
  }
}

async function removeStudent(student: any) {
  if (!confirm(`Delete ${student.firstName} ${student.lastName}?`)) return
  try {
    await api.deleteStudent(student.id)
    await loadData()
  } catch (error) {
    alert('Could not delete student.')
  }
}

function toggleTheme() {
  dark.value = !dark.value
}

onMounted(loadData)
</script>

<template>
  <div class="app-shell" :class="{ 'dark-theme': dark }">
    <header class="topbar">
      <button class="mobile-menu icon-btn md:hidden" @click="sidebarOpen = !sidebarOpen"><Menu :size="18" /></button>
      <div class="brand"><span class="brand-mark">◕</span><span>SM Info.</span></div>
      <div class="top-title"><h1>{{ activePage }}</h1><p>School Management</p></div>
      <div class="top-actions">
        <div class="theme-switch">
          <button class="theme-icon" :class="{ selected: !dark }" @click="dark = false"><Sun :size="16" /></button>
          <button class="theme-icon" :class="{ selected: dark }" @click="toggleTheme"><Moon :size="16" /></button>
        </div>
        <button class="icon-btn"><Bell :size="17" /></button>
        <button class="icon-btn"><Mail :size="17" /></button>
        <div class="profile">
          <img src="https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100&h=100&fit=crop&crop=faces" alt="Administrator">
          <span>Omar Faruk</span><ChevronDown :size="14" />
        </div>
      </div>
    </header>

    <div class="layout">
      <div v-if="sidebarOpen" class="mobile-overlay" @click="sidebarOpen = false"></div>
      <aside class="sidebar" :class="{ open: sidebarOpen }">
        <nav>
          <button v-for="item in [
            { name: 'Dashboard', icon: LayoutDashboard },
            { name: 'Student', icon: GraduationCap },
            { name: 'Courses', icon: Award },
            { name: 'Meetings', icon: UsersRound },
            { name: 'Update Calendar', icon: CalendarDays },
            { name: 'Homeworks', icon: NotebookText }
          ]" :key="item.name" class="nav-link" :class="{ active: activePage === item.name }" @click="changePage(item.name)">
            <component :is="item.icon" :size="15" />{{ item.name }}
          </button>
        </nav>
        <div class="nav-spacer"></div>
        <button class="nav-link" :class="{ active: activePage === 'Settings' }" @click="changePage('Settings')"><Settings :size="15" />Settings</button>
      </aside>

      <main class="main">
        <div v-if="errorMessage" class="error-banner">{{ errorMessage }}</div>
        <div v-if="loading" class="loading">Loading school dashboard…</div>

        <template v-else-if="activePage === 'Dashboard'">
          <div class="stats">
            <article class="stat orange"><div><strong>{{ summary.students }}</strong><span>Students</span></div><div class="stat-icon"><GraduationCap :size="29" /></div></article>
            <article class="stat purple"><div><strong>{{ summary.teachers }}</strong><span>Teachers</span></div><div class="stat-icon"><Presentation :size="29" /></div></article>
            <article class="stat cyan"><div><strong>{{ summary.privateTeachers }}</strong><span>Private Teachers</span></div><div class="stat-icon"><UserRound :size="29" /></div></article>
            <article class="stat navy"><div><strong>${{ Number(summary.totalRevenue || 0).toLocaleString() }}</strong><span>Total Avenue</span></div><div class="stat-icon"><HandCoins :size="29" /></div></article>
          </div>

          <div class="dashboard-grid">
            <article class="panel chart-panel">
              <div class="panel-head"><h2 class="panel-title">Management Value</h2><div class="pills"><span class="pill">Earning</span><span class="pill cyan">Absent</span><span class="pill orange">Present</span></div></div>
              <div class="chart-wrap"><canvas id="managementChart"></canvas></div>
            </article>

            <article class="panel gender-panel">
              <div class="gender-meta"><div>5%<small>Out of the Sex</small></div><div>35%<small>Female</small></div></div>
              <div class="gender-chart"><canvas id="genderChart"></canvas></div>
              <div class="gender-meta"><div>60%<small>Male</small></div><div></div></div>
              <div class="gender-legend"><span><i class="dot male"></i>Male&nbsp; <b>60%</b></span><span><i class="dot female"></i>Female&nbsp; <b>35%</b></span><span><i class="dot other"></i>Other&nbsp; <b>5%</b></span></div>
            </article>

            <article class="panel calendar-panel">
              <div class="calendar-head"><button @click="changeMonth(-1)"><ChevronLeft :size="15" /></button><span>{{ monthLabel }}</span><button @click="changeMonth(1)"><ChevronRight :size="15" /></button></div>
              <div class="calendar-grid">
                <div v-for="day in ['SU','MO','TU','WE','TH','FR','SA']" :key="day" class="weekday">{{ day }}</div>
                <div v-for="cell in calendarCells" :key="cell.key"><span :class="{ muted: cell.muted, today: !cell.muted && cell.day === 15 }">{{ cell.day }}</span></div>
              </div>
            </article>

            <article class="panel subject-panel">
              <div class="panel-head"><h2 class="panel-title">Subject Task</h2><div class="subject-legend"><span v-for="(color,i) in ['#fb9a55','#8177dc','#08b4cb','#4b5b9c','#ddd']" :key="color"><i class="dot" :style="{ background: color }"></i>Brand{{ i+1 }}</span></div></div>
              <div class="subject-chart"><canvas id="subjectChart"></canvas></div>
            </article>

            <article class="panel students-panel">
              <div class="panel-head"><h2 class="panel-title">Top Students</h2><select class="small-select"><option>Class 6th</option><option>Class 5th</option></select></div>
              <div v-for="student in students.slice(0,3)" :key="student.id" class="person-row">
                <div class="student-avatar">{{ student.firstName?.charAt(0) }}{{ student.lastName?.charAt(0) }}</div>
                <div class="min-w-0"><div class="person-name">{{ student.firstName }} {{ student.lastName }}</div><div class="person-sub">Class {{ student.className }} · Active</div></div>
              </div>
              <p v-if="!students.length" class="muted-copy">No students added yet.</p>
            </article>

            <article class="panel groups-panel">
              <div class="panel-head"><h2 class="panel-title">Groups</h2><button class="small-select" @click="changePage('Meetings')">View All</button></div>
              <div class="group-row"><div class="group-thumb peach">TG</div><div><div class="group-name">Teacher’s Group</div><div class="group-sub">Teacher announcements and updates</div></div></div>
              <div class="group-row"><div class="group-thumb green">10</div><div><div class="group-name">Class 10th</div><div class="group-sub">Classroom discussions and notes</div></div></div>
              <div class="group-row"><div class="group-thumb blue">NB</div><div><div class="group-name">Notice Board</div><div class="group-sub">School news and announcements</div></div></div>
            </article>
          </div>
        </template>

        <section v-else-if="activePage === 'Student'" class="panel management-page">
          <div class="management-header">
            <div><h2 class="panel-title">Student Management</h2><p class="muted-copy">Create and manage student records stored in PostgreSQL.</p></div>
            <button class="primary-btn" @click="openAddStudent"><Plus :size="16" /> Add Student</button>
          </div>
          <div class="search-box"><Search :size="17" /><input v-model="search" placeholder="Search by name, student ID or class…"></div>
          <div class="table-wrap">
            <table>
              <thead><tr><th>Student ID</th><th>Name</th><th>Gender</th><th>Class</th><th>Status</th><th>Action</th></tr></thead>
              <tbody>
                <tr v-for="student in filteredStudents" :key="student.id">
                  <td>{{ student.studentCode }}</td><td class="font-semibold">{{ student.firstName }} {{ student.lastName }}</td><td>{{ student.gender }}</td><td>{{ student.className }}</td>
                  <td><span class="status" :class="student.status === 'ACTIVE' ? 'active-status' : 'inactive-status'">{{ student.status }}</span></td>
                  <td><button class="delete-btn" title="Delete student" @click="removeStudent(student)"><Trash2 :size="15" /></button></td>
                </tr>
                <tr v-if="!filteredStudents.length"><td colspan="6" class="empty-row">No matching students found.</td></tr>
              </tbody>
            </table>
          </div>
        </section>

        <section v-else class="panel placeholder-page">
          <h2 class="panel-title">{{ activePage }}</h2>
          <p class="muted-copy">This module is scaffolded in the navigation. Connect its forms and API endpoints as your school workflow requires.</p>
          <div v-if="activePage === 'Courses'" class="mini-list"><div v-for="course in courses" :key="course.id">{{ course.courseCode }} — {{ course.name }} <span>{{ course.gradeLevel }}</span></div></div>
          <div v-if="activePage === 'Meetings'" class="mini-list"><div v-for="teacher in teachers" :key="teacher.id">{{ teacher.fullName }} <span>{{ teacher.subject }}</span></div></div>
        </section>
      </main>
    </div>

    <div v-if="showStudentModal" class="modal-backdrop" @click.self="showStudentModal = false">
      <form class="student-modal" @submit.prevent="saveStudent">
        <div class="modal-head"><div><h2>Add Student</h2><p>Create a new student record.</p></div><button type="button" class="close-btn" @click="showStudentModal = false"><X :size="18" /></button></div>
        <div class="form-grid">
          <label>Student ID<input v-model.trim="studentForm.studentCode" required placeholder="STU-1006"></label>
          <label>Class<input v-model.trim="studentForm.className" required placeholder="Grade 6"></label>
          <label>First name<input v-model.trim="studentForm.firstName" required></label>
          <label>Last name<input v-model.trim="studentForm.lastName" required></label>
          <label>Gender<select v-model="studentForm.gender"><option>MALE</option><option>FEMALE</option><option>OTHER</option></select></label>
          <label>Status<select v-model="studentForm.status"><option>ACTIVE</option><option>INACTIVE</option></select></label>
          <label class="full-field">Email<input v-model.trim="studentForm.email" type="email" placeholder="student@example.com"></label>
          <label class="full-field">Date of birth<input v-model="studentForm.dateOfBirth" type="date"></label>
        </div>
        <p v-if="formError" class="form-error">{{ formError }}</p>
        <div class="modal-actions"><button type="button" class="cancel-btn" @click="showStudentModal = false">Cancel</button><button class="primary-btn" type="submit" :disabled="saving">{{ saving ? 'Saving…' : 'Save Student' }}</button></div>
      </form>
    </div>
  </div>
</template>

<style>
.app-shell { width:min(1440px,calc(100% - 56px)); min-height:calc(100vh - 56px); margin:28px auto; background:#fff; border-radius:26px; overflow:hidden; box-shadow:0 22px 70px #232d411f; --ink:#242633; --muted:#9296a2; color:var(--ink); }
.topbar { height:92px; display:flex; align-items:center; padding:0 32px; border-bottom:1px solid #f0f1f4; gap:42px; }
.brand { width:145px; flex:none; display:flex; align-items:center; gap:10px; font-size:21px; font-weight:800; letter-spacing:-.7px; }
.brand-mark { color:#fb9a55; font-size:26px; transform:rotate(-8deg); }
.top-title h1 { font-size:21px; font-weight:700; line-height:1.25; }
.top-title p { color:var(--muted); font-size:11px; margin-top:3px; }
.top-actions { margin-left:auto; display:flex; align-items:center; gap:18px; }
.icon-btn { width:38px; height:38px; border-radius:50%; background:#f8f9fb; display:grid; place-items:center; color:#7d8290; }
.theme-switch { display:flex; border-radius:20px; background:#f8f9fb; padding:3px; gap:2px; }
.theme-icon { width:28px; height:28px; display:grid; place-items:center; border-radius:50%; color:#8c909a; }
.theme-icon.selected { background:white; color:#e9b947; }
.profile { display:flex; align-items:center; gap:9px; margin-left:12px; font-size:13px; font-weight:700; white-space:nowrap; }
.profile img { width:32px; height:32px; border-radius:50%; object-fit:cover; }
.layout { display:flex; min-height:calc(100vh - 148px); }
.sidebar { width:192px; flex:none; padding:28px 0 22px; display:flex; flex-direction:column; border-right:1px solid #fafafa; background:#fff; }
.nav-link { height:43px; padding:0 20px; display:flex; align-items:center; gap:13px; color:#858a96; font-size:11px; font-weight:500; position:relative; text-align:left; width:100%; transition:.2s; }
.nav-link:hover,.nav-link.active { color:#fb9a55; background:linear-gradient(90deg,#fff2e9,white); }
.nav-link.active { font-weight:700; }
.nav-link.active:after { content:""; position:absolute; right:0; top:8px; bottom:8px; width:3px; border-radius:4px 0 0 4px; background:#f8a16a; }
.nav-spacer { flex:1; min-height:100px; }
.main { flex:1; min-width:0; padding:27px 29px 28px; background:#fff; }
.stats { display:grid; grid-template-columns:repeat(4,minmax(0,1fr)); gap:20px; margin-bottom:27px; }
.stat { min-height:117px; border-radius:23px; color:#fff; padding:25px 27px; display:flex; justify-content:space-between; align-items:center; box-shadow:0 12px 22px #3746641f; }
.stat strong { display:block; font-size:23px; font-weight:800; letter-spacing:-.5px; }
.stat span { display:block; font-size:12px; margin-top:17px; opacity:.88; }
.stat.orange { background:linear-gradient(110deg,#fa9852,#ffc39f); box-shadow:0 12px 25px #f9b58a55; }
.stat.purple { background:linear-gradient(110deg,#766dd3,#9c91ed); box-shadow:0 12px 25px #9288df55; }
.stat.cyan { background:linear-gradient(110deg,#05abc1,#50d4e8); box-shadow:0 12px 25px #19bfd455; }
.stat.navy { background:linear-gradient(110deg,#485991,#7184c5); box-shadow:0 12px 25px #53649c55; }
.stat-icon { width:59px; height:59px; border-radius:50%; background:#fff; color:#7b78c7; display:grid; place-items:center; flex:none; }
.dashboard-grid { display:grid; grid-template-columns:minmax(0,2.05fr) minmax(220px,1fr) minmax(220px,1fr); gap:20px; }
.panel { background:#fff; border-radius:23px; box-shadow:0 8px 28px #2832460e; padding:20px; min-width:0; }
.panel-head { display:flex; align-items:center; justify-content:space-between; gap:12px; margin-bottom:16px; }
.panel-title { font-size:15px; font-weight:700; }
.chart-panel { min-height:258px; }
.chart-wrap { height:190px; position:relative; }
.pills { display:flex; gap:7px; }
.pill { border:1px solid #b9b4df; color:#8c83c7; border-radius:20px; padding:5px 12px; font-size:9px; }
.pill.cyan { border-color:#58c9d4; color:#42b7c7; }
.pill.orange { background:#fb9b59; border-color:#fb9b59; color:white; }
.gender-panel { min-height:258px; }
.gender-meta { display:flex; justify-content:space-between; font-size:10px; font-weight:700; padding:0 30px; }
.gender-meta small { display:block; color:#a3a6ae; font-size:8px; font-weight:400; margin-top:3px; }
.gender-chart { height:145px; width:100%; max-width:190px; margin:0 auto; position:relative; }
.gender-legend { display:flex; justify-content:center; gap:10px; flex-wrap:wrap; font-size:9px; margin-top:5px; color:#747985; }
.dot { display:inline-block; width:6px; height:6px; border-radius:50%; margin-right:4px; vertical-align:middle; }
.dot.male { background:#fb9a55 }.dot.female { background:#08b4cb }.dot.other { background:#d9dadd }
.calendar-panel { background:#4b5b9c; color:white; min-height:258px; padding:18px 19px; }
.calendar-head { background:white; color:#252633; border-radius:14px; height:33px; display:flex; justify-content:space-between; align-items:center; padding:0 8px; font-size:11px; font-weight:700; }
.calendar-head button { padding:4px; display:grid; place-items:center; }
.calendar-grid { display:grid; grid-template-columns:repeat(7,1fr); margin-top:14px; text-align:center; }
.calendar-grid>div { font-size:10px; height:28px; display:grid; place-items:center; }
.calendar-grid .weekday { color:#f7a06b; font-weight:700; height:24px; }
.calendar-grid .muted { color:#c2c9df; }
.calendar-grid .today { background:#fb9b59; border-radius:50%; color:white; width:25px; height:25px; margin:auto; display:grid; place-items:center; }
.subject-panel { grid-column:1; min-height:252px; }
.subject-chart { height:195px; }
.subject-legend { display:flex; gap:8px; flex-wrap:wrap; font-size:9px; color:#747985; }
.students-panel,.groups-panel { min-height:252px; }
.small-select { border:0; background:#f5f5f6; border-radius:18px; padding:7px 10px; font-size:9px; color:#777b85; }
.person-row,.group-row { display:flex; align-items:center; gap:10px; background:#f8f8f9; border-radius:15px; padding:9px 10px; margin-top:8px; min-height:53px; }
.student-avatar { width:31px; height:31px; border-radius:50%; background:#e7e4fb; color:#7469c9; display:grid; place-items:center; font-size:10px; font-weight:700; flex:none; }
.person-name,.group-name { font-size:11px; font-weight:700; }
.person-sub,.group-sub { font-size:9px; color:#999da7; margin-top:4px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis; max-width:170px; }
.person-sub { color:#f0a05e; font-weight:600; }
.group-thumb { width:35px; height:35px; border-radius:9px; display:grid; place-items:center; font-size:10px; font-weight:700; flex:none; }
.group-thumb.peach { background:#fff0e4; color:#e99558 }.group-thumb.green { background:#e6f2e8; color:#4c9864 }.group-thumb.blue { background:#e7edfb; color:#5269a5 }
.muted-copy { color:#9296a2; font-size:12px; margin-top:8px; }
.error-banner { background:#fff0f0; color:#b42318; padding:12px 15px; border-radius:12px; font-size:12px; margin-bottom:16px; }
.loading { color:#9296a2; padding:35px; text-align:center; font-size:13px; }
.management-page,.placeholder-page { min-height:400px; }
.management-header { display:flex; justify-content:space-between; align-items:center; gap:16px; margin-bottom:22px; }
.primary-btn { display:inline-flex; align-items:center; justify-content:center; gap:8px; background:#4f46a5; color:white; border-radius:10px; padding:11px 15px; font-size:12px; font-weight:600; }
.primary-btn:disabled { opacity:.6; cursor:not-allowed; }
.search-box { display:flex; align-items:center; gap:9px; border:1px solid #e8eaf0; border-radius:10px; padding:0 12px; max-width:430px; height:42px; color:#9296a2; margin-bottom:18px; }
.search-box input { outline:none; width:100%; font-size:12px; background:transparent; }
.table-wrap { overflow-x:auto; }
table { width:100%; border-collapse:collapse; text-align:left; font-size:12px; }
th { background:#f8f9fb; color:#9296a2; font-weight:600; padding:13px 12px; white-space:nowrap; }
td { border-bottom:1px solid #f0f1f4; padding:14px 12px; white-space:nowrap; }
.status { border-radius:20px; padding:5px 9px; font-size:9px; font-weight:700; }
.active-status { color:#16834b; background:#e7f7ee }.inactive-status { color:#b54745; background:#fff0ef }
.delete-btn { color:#d05b5b; padding:5px; }
.empty-row { text-align:center; color:#9296a2; padding:30px; }
.mini-list { margin-top:22px; display:grid; gap:9px; max-width:600px; }
.mini-list>div { display:flex; justify-content:space-between; padding:13px; background:#f8f9fb; border-radius:10px; font-size:12px; }
.mini-list span { color:#9296a2; }
.modal-backdrop { position:fixed; inset:0; z-index:50; background:#10182888; display:grid; place-items:center; padding:18px; }
.student-modal { width:min(540px,100%); background:white; color:#242633; border-radius:18px; padding:23px; box-shadow:0 25px 80px #10182844; }
.modal-head { display:flex; justify-content:space-between; margin-bottom:20px; }
.modal-head h2 { font-size:18px; font-weight:700; }.modal-head p { color:#9296a2; font-size:11px; margin-top:4px; }
.close-btn { color:#9296a2; padding:5px; }
.form-grid { display:grid; grid-template-columns:1fr 1fr; gap:13px; }
.form-grid label { display:grid; gap:6px; color:#656b78; font-size:11px; font-weight:600; }
.form-grid input,.form-grid select { border:1px solid #e5e7eb; border-radius:8px; height:39px; padding:0 10px; outline:none; color:#242633; font-size:12px; background:white; min-width:0; }
.full-field { grid-column:1/-1; }
.form-error { color:#b42318; font-size:11px; margin-top:12px; }
.modal-actions { display:flex; justify-content:flex-end; gap:9px; margin-top:20px; }
.cancel-btn { padding:10px 14px; color:#656b78; font-size:12px; }
.dark-theme { background:#202638; color:#f4f5f8; --ink:#f4f5f8; }
.dark-theme .topbar,.dark-theme .main,.dark-theme .sidebar { background:#202638; border-color:#30394d; }
.dark-theme .panel { background:#293247; color:#f4f5f8; }
.dark-theme .nav-link { color:#b6bdcc; }.dark-theme .nav-link.active { color:#fbab72; background:#3a3440; }
.dark-theme .person-row,.dark-theme .group-row,.dark-theme .small-select { background:#354057; color:#f4f5f8; }
.dark-theme .panel-title,.dark-theme .person-name,.dark-theme .group-name { color:#f4f5f8; }
.dark-theme .table-wrap th { background:#354057; }.dark-theme td { border-color:#354057; }
.mobile-overlay { display:none; }
@media(max-width:1100px) { .stats { grid-template-columns:repeat(2,minmax(0,1fr)); }.dashboard-grid { grid-template-columns:repeat(2,minmax(0,1fr)); }.chart-panel,.subject-panel { grid-column:span 2; } }
@media(max-width:720px) {
 .app-shell { width:100%; margin:0; min-height:100vh; border-radius:0; }
 .topbar { height:76px; padding:0 15px; gap:12px; }.brand { width:auto; font-size:17px; }.brand-mark { font-size:22px; }.top-title { display:none; }.top-actions { gap:7px; }.profile span,.profile svg { display:none; }
 .layout { min-height:calc(100vh - 76px); }.sidebar { position:fixed; z-index:42; top:76px; bottom:0; left:0; width:205px; transform:translateX(-110%); transition:transform .25s; box-shadow:12px 12px 30px #26334a22; }.sidebar.open { transform:translateX(0); }.mobile-overlay { display:block; position:fixed; inset:76px 0 0; background:#10182855; z-index:40; }
 .main { padding:20px 14px; }.stats { gap:11px; margin-bottom:15px; }.stat { padding:16px; min-height:100px; border-radius:17px; }.stat strong { font-size:19px; }.stat span { font-size:10px; margin-top:11px; }.stat-icon { width:42px; height:42px; }.dashboard-grid { grid-template-columns:1fr; gap:13px; }.chart-panel,.subject-panel { grid-column:auto; }.panel { padding:17px; border-radius:18px; }.chart-wrap { height:210px; }.subject-chart { height:230px; }.management-header { align-items:flex-start; flex-direction:column; }
}
@media(max-width:390px) { .stat { padding:12px; }.stat-icon { display:none; }.pills { gap:4px; }.pill { padding:4px 7px; }.form-grid { grid-template-columns:1fr; }.full-field { grid-column:auto; } }
</style>
