// 全局变量
const API_BASE_URL = 'http://localhost:8081/api';
let currentStudents = [];
let currentDormitories = [];
let currentResults = [];

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    // 绑定表单提交事件
    document.getElementById('studentForm').addEventListener('submit', handleStudentFormSubmit);
    document.getElementById('assignmentForm').addEventListener('submit', handleAssignmentFormSubmit);
    document.getElementById('addDormitoryForm').addEventListener('submit', handleAddDormitoryFormSubmit);
    
    // 绑定AI分析复选框事件
    document.getElementById('useAiAnalysis').addEventListener('change', function() {
        const aiPromptSection = document.getElementById('aiPromptSection');
        aiPromptSection.style.display = this.checked ? 'block' : 'none';
    });
    
    // 默认显示学生表单
    showStudentForm();
});

// 显示学生信息登记表单
function showStudentForm() {
    document.getElementById('studentFormSection').style.display = 'block';
    document.getElementById('managementPanel').style.display = 'none';
    
    // 更新导航栏状态
    updateNavigation('student');
}

// 显示管理后台面板
function showManagementPanel() {
    document.getElementById('studentFormSection').style.display = 'none';
    document.getElementById('managementPanel').style.display = 'block';
    
    // 更新导航栏状态
    updateNavigation('management');
    
    // 加载管理数据
    loadStudents();
    loadDormitories();
    loadAssignmentResults();
}

// 更新导航栏状态
function updateNavigation(activeTab) {
    const navLinks = document.querySelectorAll('.nav-link');
    navLinks.forEach(link => link.classList.remove('active'));
    
    if (activeTab === 'student') {
        document.querySelector('a[onclick="showStudentForm()"]').classList.add('active');
    } else if (activeTab === 'management') {
        document.querySelector('a[onclick="showManagementPanel()"]').classList.add('active');
    }
}

// 处理学生表单提交
async function handleStudentFormSubmit(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const studentData = {
        name: formData.get('name'),
        studentNumber: formData.get('studentNumber'),
        gender: formData.get('gender'),
        className: formData.get('className'),
        phone: formData.get('phone'),
        email: formData.get('email'),
        sleepSchedule: formData.get('sleepSchedule') || null,
        gamingPreference: formData.get('gamingPreference') || null,
        bathingFrequency: formData.get('bathingFrequency') || null,
        sportPreference: formData.get('sportPreference') || null,
        photographyPreference: formData.get('photographyPreference') || null,
        interests: formData.get('interests') ? formData.get('interests').split(',').map(s => s.trim()) : [],
        additionalInfo: formData.get('additionalInfo')
    };
    
    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/students`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(studentData)
        });
        
        if (response.ok) {
            showAlert('学生信息提交成功！', 'success');
            event.target.reset();
        } else {
            showAlert('提交失败，请检查信息是否正确', 'danger');
        }
    } catch (error) {
        console.error('提交学生信息失败:', error);
        showAlert('网络错误，请稍后重试', 'danger');
    } finally {
        hideLoading();
    }
}

// 处理宿舍分配表单提交
async function handleAssignmentFormSubmit(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const assignmentData = {
        batchName: formData.get('batchName'),
        className: formData.get('className'),
        gender: formData.get('gender'),
        availableDormitories: formData.get('availableDormitories') ? 
            formData.get('availableDormitories').split(',').map(s => s.trim()) : [],
        useAiAnalysis: formData.get('useAiAnalysis') === 'on',
        aiPrompt: formData.get('aiPrompt')
    };
    
    try {
        showLoading();
        showAssignmentProgress();
        
        const response = await fetch(`${API_BASE_URL}/assignments/perform`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(assignmentData)
        });
        
        if (response.ok) {
            const result = await response.json();
            showAlert('宿舍分配完成！', 'success');
            showAssignmentResult(result);
            loadAssignmentResults(); // 刷新结果列表
        } else {
            showAlert('分配失败，请检查输入信息', 'danger');
        }
    } catch (error) {
        console.error('宿舍分配失败:', error);
        showAlert('网络错误，请稍后重试', 'danger');
    } finally {
        hideLoading();
        hideAssignmentProgress();
    }
}

// 处理添加宿舍表单提交
async function handleAddDormitoryFormSubmit(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    const dormitoryData = {
        building: formData.get('building'),
        roomNumber: formData.get('roomNumber'),
        gender: formData.get('gender'),
        capacity: parseInt(formData.get('capacity')),
        description: formData.get('description')
    };
    
    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/dormitories`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(dormitoryData)
        });
        
        if (response.ok) {
            showAlert('宿舍添加成功！', 'success');
            event.target.reset();
            bootstrap.Modal.getInstance(document.getElementById('addDormitoryModal')).hide();
            loadDormitories(); // 刷新宿舍列表
        } else {
            showAlert('添加失败，请检查信息是否正确', 'danger');
        }
    } catch (error) {
        console.error('添加宿舍失败:', error);
        showAlert('网络错误，请稍后重试', 'danger');
    } finally {
        hideLoading();
    }
}

// 加载学生列表
async function loadStudents() {
    try {
        const response = await fetch(`${API_BASE_URL}/students`);
        if (response.ok) {
            currentStudents = await response.json();
            renderStudentsTable();
        }
    } catch (error) {
        console.error('加载学生列表失败:', error);
        showAlert('加载学生列表失败', 'danger');
    }
}

// 渲染学生表格
function renderStudentsTable() {
    const tbody = document.querySelector('#studentsTable tbody');
    tbody.innerHTML = '';
    
    currentStudents.forEach(student => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${student.name}</td>
            <td>${student.studentNumber}</td>
            <td>${student.gender === 'MALE' ? '男' : '女'}</td>
            <td>${student.className}</td>
            <td>
                <span class="badge ${getStatusBadgeClass(student.assignmentStatus)}">
                    ${getStatusText(student.assignmentStatus)}
                </span>
            </td>
            <td>${student.roomNumber || '-'}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="editStudent(${student.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteStudent(${student.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 加载宿舍列表
async function loadDormitories() {
    try {
        const response = await fetch(`${API_BASE_URL}/dormitories`);
        if (response.ok) {
            currentDormitories = await response.json();
            renderDormitoriesTable();
        }
    } catch (error) {
        console.error('加载宿舍列表失败:', error);
        showAlert('加载宿舍列表失败', 'danger');
    }
}

// 渲染宿舍表格
function renderDormitoriesTable() {
    const tbody = document.querySelector('#dormitoriesTable tbody');
    tbody.innerHTML = '';
    
    currentDormitories.forEach(dormitory => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${dormitory.building}</td>
            <td>${dormitory.roomNumber}</td>
            <td>${dormitory.gender === 'MALE' ? '男' : '女'}</td>
            <td>${dormitory.capacity}</td>
            <td>${dormitory.assignedCount}</td>
            <td>
                <span class="badge ${getDormitoryStatusBadgeClass(dormitory.status)}">
                    ${getDormitoryStatusText(dormitory.status)}
                </span>
            </td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="editDormitory(${dormitory.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteDormitory(${dormitory.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 加载分配结果列表
async function loadAssignmentResults() {
    try {
        const response = await fetch(`${API_BASE_URL}/assignments/results`);
        if (response.ok) {
            currentResults = await response.json();
            renderResultsTable();
        }
    } catch (error) {
        console.error('加载分配结果失败:', error);
        showAlert('加载分配结果失败', 'danger');
    }
}

// 渲染分配结果表格
function renderResultsTable() {
    const tbody = document.querySelector('#resultsTable tbody');
    tbody.innerHTML = '';
    
    currentResults.forEach(result => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${result.batchName}</td>
            <td>${result.className}</td>
            <td>${result.gender === 'MALE' ? '男' : '女'}</td>
            <td>${new Date(result.createdAt).toLocaleString()}</td>
            <td>
                <span class="badge ${getResultStatusBadgeClass(result.status)}">
                    ${getResultStatusText(result.status)}
                </span>
            </td>
            <td>
                <button class="btn btn-sm btn-outline-info" onclick="viewResult(${result.id})">
                    <i class="fas fa-eye"></i>
                </button>
                <button class="btn btn-sm btn-outline-success" onclick="exportResult(${result.id})">
                    <i class="fas fa-download"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 显示分配进度
function showAssignmentProgress() {
    document.getElementById('assignmentProgress').style.display = 'block';
    const progressBar = document.querySelector('#assignmentProgress .progress-bar');
    progressBar.style.width = '0%';
    
    // 模拟进度
    let progress = 0;
    const interval = setInterval(() => {
        progress += Math.random() * 20;
        if (progress > 90) progress = 90;
        progressBar.style.width = progress + '%';
    }, 500);
    
    // 存储interval ID以便后续清除
    progressBar.dataset.intervalId = interval;
}

// 隐藏分配进度
function hideAssignmentProgress() {
    document.getElementById('assignmentProgress').style.display = 'none';
    const progressBar = document.querySelector('#assignmentProgress .progress-bar');
    if (progressBar.dataset.intervalId) {
        clearInterval(progressBar.dataset.intervalId);
    }
    progressBar.style.width = '100%';
}

// 显示分配结果
function showAssignmentResult(result) {
    const resultDiv = document.getElementById('assignmentResult');
    resultDiv.style.display = 'block';
    
    let html = `
        <div class="alert alert-success">
            <h6><i class="fas fa-check-circle me-2"></i>分配完成</h6>
            <p class="mb-0">批次: ${result.batchName}</p>
            <p class="mb-0">班级: ${result.className}</p>
            <p class="mb-0">性别: ${result.gender === 'MALE' ? '男' : '女'}</p>
        </div>
    `;
    
    if (result.dormitoryAssignments && result.dormitoryAssignments.length > 0) {
        html += '<h6>分配详情:</h6>';
        html += '<div class="table-responsive">';
        html += '<table class="table table-sm">';
        html += '<thead><tr><th>宿舍</th><th>学生</th></tr></thead><tbody>';
        
        result.dormitoryAssignments.forEach(assignment => {
            const students = assignment.students.map(s => s.name).join(', ');
            html += `<tr><td>${assignment.building}-${assignment.roomNumber}</td><td>${students}</td></tr>`;
        });
        
        html += '</tbody></table></div>';
    }
    
    if (result.aiAnalysis) {
        html += `
            <div class="mt-3">
                <h6><i class="fas fa-robot me-2"></i>AI分析结果</h6>
                <div class="alert alert-info">
                    <small>${result.aiAnalysis}</small>
                </div>
            </div>
        `;
    }
    
    resultDiv.innerHTML = html;
}

// 导出学生信息
async function exportStudents() {
    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/export/students/excel`);
        
        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `学生信息_${new Date().toISOString().slice(0, 10)}.xlsx`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);
            showAlert('导出成功！', 'success');
        } else {
            showAlert('导出失败', 'danger');
        }
    } catch (error) {
        console.error('导出学生信息失败:', error);
        showAlert('导出失败', 'danger');
    } finally {
        hideLoading();
    }
}

// 导出所有分配结果
async function exportAllResults() {
    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/export/all-assignment-results/excel`);
        
        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `所有分配结果_${new Date().toISOString().slice(0, 10)}.xlsx`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);
            showAlert('导出成功！', 'success');
        } else {
            showAlert('导出失败', 'danger');
        }
    } catch (error) {
        console.error('导出分配结果失败:', error);
        showAlert('导出失败', 'danger');
    } finally {
        hideLoading();
    }
}

// 导出单个分配结果
async function exportResult(resultId) {
    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/export/assignment-results/${resultId}/excel`);
        
        if (response.ok) {
            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `分配结果_${resultId}_${new Date().toISOString().slice(0, 10)}.xlsx`;
            document.body.appendChild(a);
            a.click();
            window.URL.revokeObjectURL(url);
            document.body.removeChild(a);
            showAlert('导出成功！', 'success');
        } else {
            showAlert('导出失败', 'danger');
        }
    } catch (error) {
        console.error('导出分配结果失败:', error);
        showAlert('导出失败', 'danger');
    } finally {
        hideLoading();
    }
}

// 查看分配结果详情
async function viewResult(resultId) {
    try {
        const response = await fetch(`${API_BASE_URL}/assignments/results/${resultId}`);
        if (response.ok) {
            const result = await response.json();
            // 这里可以打开一个模态框显示详细结果
            showAssignmentResult(result);
        }
    } catch (error) {
        console.error('查看分配结果失败:', error);
        showAlert('查看结果失败', 'danger');
    }
}

// 加载宿舍统计信息
async function loadDormitoryStatistics() {
    try {
        const response = await fetch(`${API_BASE_URL}/dormitories/statistics`);
        if (response.ok) {
            const stats = await response.json();
            showAlert(`宿舍统计: 总计${stats.totalDormitories}个，可用${stats.availableDormitories}个，已满${stats.fullDormitories}个，利用率${(stats.getUtilizationRate() * 100).toFixed(1)}%`, 'info');
        }
    } catch (error) {
        console.error('加载宿舍统计失败:', error);
        showAlert('加载统计信息失败', 'danger');
    }
}

// 添加宿舍
async function addDormitory() {
    const form = document.getElementById('addDormitoryForm');
    const formData = new FormData(form);
    
    const dormitoryData = {
        building: formData.get('building'),
        roomNumber: formData.get('roomNumber'),
        gender: formData.get('gender'),
        capacity: parseInt(formData.get('capacity')),
        description: formData.get('description')
    };
    
    try {
        showLoading();
        const response = await fetch(`${API_BASE_URL}/dormitories`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(dormitoryData)
        });
        
        if (response.ok) {
            showAlert('宿舍添加成功！', 'success');
            form.reset();
            bootstrap.Modal.getInstance(document.getElementById('addDormitoryModal')).hide();
            loadDormitories();
        } else {
            showAlert('添加失败，请检查信息是否正确', 'danger');
        }
    } catch (error) {
        console.error('添加宿舍失败:', error);
        showAlert('网络错误，请稍后重试', 'danger');
    } finally {
        hideLoading();
    }
}

// 工具函数
function showLoading() {
    document.getElementById('loadingIndicator').style.display = 'block';
}

function hideLoading() {
    document.getElementById('loadingIndicator').style.display = 'none';
}

function showAlert(message, type) {
    const alertContainer = document.getElementById('alertContainer');
    const alertId = 'alert-' + Date.now();
    
    const alertHtml = `
        <div id="${alertId}" class="alert alert-${type} alert-dismissible fade show" role="alert">
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    
    alertContainer.insertAdjacentHTML('beforeend', alertHtml);
    
    // 5秒后自动消失
    setTimeout(() => {
        const alert = document.getElementById(alertId);
        if (alert) {
            bootstrap.Alert.getOrCreateInstance(alert).close();
        }
    }, 5000);
}

function getStatusBadgeClass(status) {
    switch (status) {
        case 'PENDING': return 'bg-warning';
        case 'ASSIGNED': return 'bg-success';
        case 'CONFIRMED': return 'bg-info';
        default: return 'bg-secondary';
    }
}

function getStatusText(status) {
    switch (status) {
        case 'PENDING': return '待分配';
        case 'ASSIGNED': return '已分配';
        case 'CONFIRMED': return '已确认';
        default: return '未知';
    }
}

function getDormitoryStatusBadgeClass(status) {
    switch (status) {
        case 'AVAILABLE': return 'bg-success';
        case 'FULL': return 'bg-warning';
        case 'MAINTENANCE': return 'bg-info';
        case 'CLOSED': return 'bg-danger';
        default: return 'bg-secondary';
    }
}

function getDormitoryStatusText(status) {
    switch (status) {
        case 'AVAILABLE': return '可用';
        case 'FULL': return '已满';
        case 'MAINTENANCE': return '维护中';
        case 'CLOSED': return '已关闭';
        default: return '未知';
    }
}

function getResultStatusBadgeClass(status) {
    switch (status) {
        case 'PENDING': return 'bg-warning';
        case 'PROCESSING': return 'bg-info';
        case 'COMPLETED': return 'bg-success';
        case 'FAILED': return 'bg-danger';
        default: return 'bg-secondary';
    }
}

function getResultStatusText(status) {
    switch (status) {
        case 'PENDING': return '待处理';
        case 'PROCESSING': return '处理中';
        case 'COMPLETED': return '已完成';
        case 'FAILED': return '失败';
        default: return '未知';
    }
}

// 占位函数，用于后续扩展
function editStudent(id) {
    showAlert('编辑功能待实现', 'info');
}

function deleteStudent(id) {
    if (confirm('确定要删除这个学生吗？')) {
        showAlert('删除功能待实现', 'info');
    }
}

function editDormitory(id) {
    showAlert('编辑功能待实现', 'info');
}

function deleteDormitory(id) {
    if (confirm('确定要删除这个宿舍吗？')) {
        showAlert('删除功能待实现', 'info');
    }
}
