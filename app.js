/**
 * Student Grade Tracker Pro
 * Application Logic
 */

// --- State Management ---
let students = [];

// Load from LocalStorage if available
const loadStudents = () => {
    const saved = localStorage.getItem('gradeTracker_students');
    if (saved) {
        students = JSON.parse(saved);
        updateAllViews();
    }
};

const saveStudents = () => {
    localStorage.setItem('gradeTracker_students', JSON.stringify(students));
    updateAllViews();
};

// --- Core Logic ---
const calculateAverage = (grades) => {
    const sum = grades.reduce((acc, val) => acc + val, 0);
    return sum / grades.length;
};

const getLetterGrade = (avg) => {
    if (avg >= 90) return 'A';
    if (avg >= 80) return 'B';
    if (avg >= 70) return 'C';
    if (avg >= 60) return 'D';
    return 'F';
};

// --- DOM Elements ---
const navItems = document.querySelectorAll('.nav-item');
const viewSections = document.querySelectorAll('.view-section');
const pageTitle = document.getElementById('page-title');
const currentDate = document.getElementById('current-date');

// Form
const addStudentForm = document.getElementById('add-student-form');

// --- Initialization ---
document.addEventListener('DOMContentLoaded', () => {
    // Set current date
    const options = { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
    currentDate.textContent = new Date().toLocaleDateString(undefined, options);

    // Navigation setup
    navItems.forEach(item => {
        item.addEventListener('click', () => {
            const target = item.getAttribute('data-target');
            
            // Update active states
            navItems.forEach(nav => nav.classList.remove('active'));
            item.classList.add('active');
            
            viewSections.forEach(section => section.classList.remove('active'));
            document.getElementById(target).classList.add('active');

            // Update title
            pageTitle.textContent = item.textContent.trim();

            // Refresh specific view if needed
            if(target === 'dashboard') updateDashboard();
            if(target === 'full-report') updateReport();
            if(target === 'top-performers') updateTopPerformers();
        });
    });

    // Form setup
    addStudentForm.addEventListener('submit', handleAddStudent);

    // Search setup
    document.getElementById('search-btn').addEventListener('click', handleSearch);
    document.getElementById('search-input').addEventListener('keyup', (e) => {
        if(e.key === 'Enter') handleSearch();
    });

    // Load initial data
    loadStudents();
});

// --- Actions ---

const handleAddStudent = (e) => {
    e.preventDefault();

    const id = document.getElementById('student-id').value.trim();
    const name = document.getElementById('student-name').value.trim();
    
    // Check if ID exists
    if (students.some(s => s.id.toLowerCase() === id.toLowerCase())) {
        showToast('Student ID already exists!', 'error');
        return;
    }

    const math = parseFloat(document.getElementById('grade-math').value);
    const sci = parseFloat(document.getElementById('grade-sci').value);
    const eng = parseFloat(document.getElementById('grade-eng').value);
    const his = parseFloat(document.getElementById('grade-his').value);
    const cs = parseFloat(document.getElementById('grade-cs').value);

    const grades = [math, sci, eng, his, cs];
    const avg = calculateAverage(grades);
    const letter = getLetterGrade(avg);

    const newStudent = {
        id,
        name,
        grades,
        avg: parseFloat(avg.toFixed(1)),
        letter
    };

    students.push(newStudent);
    saveStudents();
    
    addStudentForm.reset();
    showToast('Student added successfully!', 'success');
};

const handleSearch = () => {
    const query = document.getElementById('search-input').value.trim().toLowerCase();
    const type = document.getElementById('search-type').value;
    const resultsCard = document.getElementById('search-results-card');
    const tbody = document.querySelector('#search-table tbody');

    if (!query) {
        resultsCard.style.display = 'none';
        return;
    }

    const results = students.filter(student => {
        if (type === 'name') return student.name.toLowerCase().includes(query);
        return student.id.toLowerCase() === query;
    });

    tbody.innerHTML = '';

    if (results.length === 0) {
        tbody.innerHTML = '<tr><td colspan="4" style="text-align:center">No students found matching your query.</td></tr>';
    } else {
        results.forEach(student => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${student.id}</td>
                <td>${student.name}</td>
                <td>${student.avg}</td>
                <td><span class="badge badge-${student.letter.toLowerCase()}">${student.letter}</span></td>
            `;
            tbody.appendChild(tr);
        });
    }

    resultsCard.style.display = 'block';
};

// --- View Updates ---

const updateAllViews = () => {
    updateDashboard();
    updateReport();
    updateTopPerformers();
};

const updateDashboard = () => {
    document.getElementById('stat-total-students').textContent = students.length;

    if (students.length === 0) {
        document.getElementById('stat-class-avg').textContent = '0.0';
        document.getElementById('stat-top-performer').textContent = '-';
        document.getElementById('stat-lowest-performer').textContent = '-';
        
        ['a', 'b', 'c', 'd', 'f'].forEach(g => {
            document.getElementById(`count-${g}`).textContent = '0';
            document.getElementById(`bar-${g}`).style.width = '0%';
        });
        return;
    }

    // Averages and Extremes
    const totalAvg = students.reduce((sum, s) => sum + s.avg, 0) / students.length;
    document.getElementById('stat-class-avg').textContent = totalAvg.toFixed(1);

    const sorted = [...students].sort((a, b) => b.avg - a.avg);
    document.getElementById('stat-top-performer').textContent = sorted[0].name.length > 10 ? sorted[0].name.substring(0,10)+'...' : sorted[0].name;
    
    const lowest = sorted[sorted.length - 1];
    document.getElementById('stat-lowest-performer').textContent = lowest.name.length > 10 ? lowest.name.substring(0,10)+'...' : lowest.name;

    // Distribution
    const dist = { A: 0, B: 0, C: 0, D: 0, F: 0 };
    students.forEach(s => dist[s.letter]++);

    const maxCount = Math.max(...Object.values(dist)) || 1;

    Object.keys(dist).forEach(key => {
        const lowerKey = key.toLowerCase();
        document.getElementById(`count-${lowerKey}`).textContent = dist[key];
        const percent = (dist[key] / maxCount) * 100;
        document.getElementById(`bar-${lowerKey}`).style.width = `${percent}%`;
    });
};

const updateReport = () => {
    const tbody = document.querySelector('#report-table tbody');
    const emptyState = document.getElementById('empty-report');
    const tableHeader = document.querySelector('.data-table');

    tbody.innerHTML = '';

    if (students.length === 0) {
        emptyState.style.display = 'block';
        tableHeader.style.display = 'none';
        return;
    }

    emptyState.style.display = 'none';
    tableHeader.style.display = 'table';

    const sorted = [...students].sort((a, b) => b.avg - a.avg);

    sorted.forEach(student => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${student.id}</td>
            <td>${student.name}</td>
            <td>${student.grades[0]}</td>
            <td>${student.grades[1]}</td>
            <td>${student.grades[2]}</td>
            <td>${student.grades[3]}</td>
            <td>${student.grades[4]}</td>
            <td><strong>${student.avg}</strong></td>
            <td><span class="badge badge-${student.letter.toLowerCase()}">${student.letter}</span></td>
        `;
        tbody.appendChild(tr);
    });
};

const updateTopPerformers = () => {
    const container = document.getElementById('top-performers-container');
    const emptyState = document.getElementById('empty-top');

    container.innerHTML = '';

    if (students.length === 0) {
        emptyState.style.display = 'block';
        return;
    }

    emptyState.style.display = 'none';

    const sorted = [...students].sort((a, b) => b.avg - a.avg);
    const limit = Math.min(3, sorted.length);

    for (let i = 0; i < limit; i++) {
        const student = sorted[i];
        const rank = i + 1;
        
        const card = document.createElement('div');
        card.className = 'glass-card performer-card';
        card.innerHTML = `
            <div class="rank-badge rank-${rank}">#${rank}</div>
            <div class="perf-header">
                <span class="perf-name">${student.name}</span>
                <span class="perf-id">${student.id}</span>
            </div>
            <div class="perf-stats">
                <div>
                    <div style="font-size: 0.8rem; color: var(--text-secondary)">Average Score</div>
                    <div style="font-size: 1.5rem; font-weight: bold">${student.avg}</div>
                </div>
                <span class="badge badge-${student.letter.toLowerCase()}" style="font-size: 1.2rem">${student.letter}</span>
            </div>
            <div style="margin-top: 16px; display: grid; grid-template-columns: repeat(5, 1fr); gap: 4px; text-align: center; font-size: 0.8rem;">
                <div>Math<br><strong>${student.grades[0]}</strong></div>
                <div>Sci<br><strong>${student.grades[1]}</strong></div>
                <div>Eng<br><strong>${student.grades[2]}</strong></div>
                <div>His<br><strong>${student.grades[3]}</strong></div>
                <div>CS<br><strong>${student.grades[4]}</strong></div>
            </div>
        `;
        container.appendChild(card);
    }
};

// --- Utility Functions ---

const showToast = (message, type = 'success') => {
    const toast = document.getElementById('toast');
    const msgEl = document.getElementById('toast-message');
    
    msgEl.textContent = message;
    toast.className = `toast show ${type}`;
    
    setTimeout(() => {
        toast.className = 'toast';
    }, 3000);
};

// Export to CSV
document.getElementById('export-btn')?.addEventListener('click', () => {
    if(students.length === 0) return;
    
    let csv = 'ID,Name,Math,Science,English,History,CS,Average,Grade\n';
    students.forEach(s => {
        csv += `${s.id},${s.name},${s.grades.join(',')},${s.avg},${s.letter}\n`;
    });
    
    const blob = new Blob([csv], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.setAttribute('hidden', '');
    a.setAttribute('href', url);
    a.setAttribute('download', 'GradeTracker_Report.csv');
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
});
