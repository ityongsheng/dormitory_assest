// 管理员界面JavaScript

let currentUser = null;
let authToken = null;

// 页面加载时初始化
document.addEventListener('DOMContentLoaded', function() {
    initializeAuth();
    loadUsers();
});

// 初始化认证
function initializeAuth() {
    authToken = localStorage.getItem('token');
    const userData = localStorage.getItem('user');
    
    if (!authToken || !userData) {
        window.location.href = '/login.html';
        return;
    }
    
    try {
        currentUser = JSON.parse(userData);
        document.getElementById('userName').textContent = currentUser.realName || currentUser.username;
        
        // 验证token是否有效
        validateToken();
    } catch (e) {
        console.error('解析用户数据失败:', e);
        logout();
    }
}

// 验证token
async function validateToken() {
    try {
        const response = await fetch('/api/auth/me', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('Token验证失败');
        }
    } catch (error) {
        console.error('Token验证失败:', error);
        showAlert('登录已过期，请重新登录', 'warning');
        setTimeout(() => logout(), 2000);
    }
}

// 显示/隐藏内容区域
function showSection(sectionName) {
    // 隐藏所有内容区域
    const sections = document.querySelectorAll('.content-section');
    sections.forEach(section => section.style.display = 'none');
    
    // 显示选中的区域
    document.getElementById(sectionName + 'Section').style.display = 'block';
    
    // 更新侧边栏活动状态
    const navLinks = document.querySelectorAll('.sidebar .nav-link');
    navLinks.forEach(link => link.classList.remove('active'));
    event.target.classList.add('active');
    
    // 根据区域加载相应数据
    switch(sectionName) {
        case 'users':
            loadUsers();
            break;
        case 'dormitories':
            loadDormitories();
            break;
        case 'students':
            loadStudents();
            break;
        case 'results':
            loadResults();
            break;
    }
}

// 加载用户列表
async function loadUsers() {
    try {
        showLoading(true);
        const response = await fetch('/api/users', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('加载用户列表失败');
        }
        
        const users = await response.json();
        renderUsersTable(users);
    } catch (error) {
        console.error('加载用户列表失败:', error);
        showAlert('加载用户列表失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 渲染用户表格
function renderUsersTable(users) {
    const tbody = document.querySelector('#usersTable tbody');
    tbody.innerHTML = '';
    
    users.forEach(user => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${user.username}</td>
            <td>${user.realName}</td>
            <td><span class="badge bg-${getRoleBadgeColor(user.role)}">${getRoleText(user.role)}</span></td>
            <td><span class="badge bg-${user.enabled ? 'success' : 'danger'}">${user.enabled ? '启用' : '禁用'}</span></td>
            <td>${user.lastLogin ? new Date(user.lastLogin).toLocaleString() : '从未登录'}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="editUser(${user.id})">
                    <i class="fas fa-edit"></i>
                </button>
                <button class="btn btn-sm btn-outline-${user.enabled ? 'warning' : 'success'}" 
                        onclick="toggleUserStatus(${user.id})">
                    <i class="fas fa-${user.enabled ? 'ban' : 'check'}"></i>
                </button>
                ${user.role !== 'ROOT' ? `
                    <button class="btn btn-sm btn-outline-danger" onclick="deleteUser(${user.id})">
                        <i class="fas fa-trash"></i>
                    </button>
                ` : ''}
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 获取角色徽章颜色
function getRoleBadgeColor(role) {
    switch(role) {
        case 'ROOT': return 'danger';
        case 'ADMIN': return 'primary';
        case 'STUDENT': return 'info';
        default: return 'secondary';
    }
}

// 获取角色文本
function getRoleText(role) {
    switch(role) {
        case 'ROOT': return '超级管理员';
        case 'ADMIN': return '管理员';
        case 'STUDENT': return '学生';
        default: return role;
    }
}

// 添加用户
async function addUser() {
    const form = document.getElementById('addUserForm');
    const formData = new FormData(form);
    
    const userData = {
        username: formData.get('username'),
        password: formData.get('password'),
        realName: formData.get('realName'),
        role: formData.get('role')
    };
    
    try {
        showLoading(true);
        const response = await fetch('/api/users', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify(userData)
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '添加用户失败');
        }
        
        showAlert('用户添加成功', 'success');
        bootstrap.Modal.getInstance(document.getElementById('addUserModal')).hide();
        form.reset();
        loadUsers();
    } catch (error) {
        console.error('添加用户失败:', error);
        showAlert(error.message || '添加用户失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 批量导入学生
async function batchImportStudents() {
    const form = document.getElementById('batchImportForm');
    const formData = new FormData(form);
    const fileInput = document.getElementById('csvFile');
    
    // 检查是否选择了文件
    if (!fileInput.files || fileInput.files.length === 0) {
        showAlert('请选择CSV文件', 'warning');
        return;
    }
    
    const file = fileInput.files[0];
    
    // 检查文件类型
    if (!file.name.toLowerCase().endsWith('.csv')) {
        showAlert('请选择CSV格式文件', 'warning');
        return;
    }
    
    // 检查文件大小（限制10MB）
    if (file.size > 10 * 1024 * 1024) {
        showAlert('文件大小不能超过10MB', 'warning');
        return;
    }
    
    // 添加文件到FormData
    formData.append('file', file);
    
    try {
        console.log('开始批量导入CSV文件:', file.name, '大小:', file.size, 'bytes');
        showLoading(true);
        
        const response = await fetch('/api/students/import-csv', {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${authToken}`
            },
            body: formData
        });
        
        const result = await response.json();
        console.log('批量导入结果:', result);
        
        if (response.ok && result.success) {
            // 显示详细的导入结果
            let message = `导入完成！成功: ${result.successCount}条，失败: ${result.failureCount}条`;
            
            if (result.failureCount > 0 && result.failureList && result.failureList.length > 0) {
                message += '\n\n失败详情：\n' + result.failureList.slice(0, 5).join('\n');
                if (result.failureList.length > 5) {
                    message += `\n... 还有${result.failureList.length - 5}条失败记录`;
                }
            }
            
            showAlert(message, result.failureCount > 0 ? 'warning' : 'success');
            
            // 关闭模态框并重置表单
            bootstrap.Modal.getInstance(document.getElementById('batchImportModal')).hide();
            form.reset();
            
            // 刷新学生列表
            if (typeof loadStudents === 'function') {
                loadStudents();
            }
        } else {
            throw new Error(result.message || '批量导入失败');
        }
    } catch (error) {
        console.error('批量导入失败:', error);
        showAlert(error.message || '批量导入失败，请检查文件格式', 'danger');
    } finally {
        showLoading(false);
    }
}

// 切换用户状态
async function toggleUserStatus(userId) {
    try {
        showLoading(true);
        const response = await fetch(`/api/users/${userId}/toggle-status`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '切换用户状态失败');
        }
        
        showAlert('用户状态更新成功', 'success');
        loadUsers();
    } catch (error) {
        console.error('切换用户状态失败:', error);
        showAlert(error.message || '切换用户状态失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 删除用户
async function deleteUser(userId) {
    if (!confirm('确定要删除这个用户吗？此操作不可撤销。')) {
        return;
    }
    
    try {
        showLoading(true);
        const response = await fetch(`/api/users/${userId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '删除用户失败');
        }
        
        showAlert('用户删除成功', 'success');
        loadUsers();
    } catch (error) {
        console.error('删除用户失败:', error);
        showAlert(error.message || '删除用户失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 加载宿舍列表
async function loadDormitories() {
    try {
        showLoading(true);
        const response = await fetch('/api/dormitories', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('加载宿舍列表失败');
        }
        
        const dormitories = await response.json();
        renderDormitoriesTable(dormitories);
    } catch (error) {
        console.error('加载宿舍列表失败:', error);
        showAlert('加载宿舍列表失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 渲染宿舍表格
function renderDormitoriesTable(dormitories) {
    const tbody = document.querySelector('#dormitoriesTable tbody');
    tbody.innerHTML = '';
    
    dormitories.forEach(dormitory => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${dormitory.building}</td>
            <td>${dormitory.roomNumber}</td>
            <td><strong>${dormitory.fullRoomNumber}</strong></td>
            <td><span class="badge bg-${dormitory.gender === 'MALE' ? 'primary' : 'info'}">${dormitory.gender === 'MALE' ? '男' : '女'}</span></td>
            <td>${dormitory.capacity}</td>
            <td>${dormitory.assignedCount}</td>
            <td><span class="badge bg-${getDormitoryStatusColor(dormitory.status)}">${getDormitoryStatusText(dormitory.status)}</span></td>
            <td>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteDormitory(${dormitory.id}, '${dormitory.fullRoomNumber}')" 
                        title="删除宿舍">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 获取宿舍状态颜色
function getDormitoryStatusColor(status) {
    switch(status) {
        case 'AVAILABLE': return 'success';
        case 'FULL': return 'warning';
        case 'MAINTENANCE': return 'info';
        case 'CLOSED': return 'danger';
        default: return 'secondary';
    }
}

// 获取宿舍状态文本
function getDormitoryStatusText(status) {
    switch(status) {
        case 'AVAILABLE': return '可用';
        case 'FULL': return '已满';
        case 'MAINTENANCE': return '维护中';
        case 'CLOSED': return '已关闭';
        default: return status;
    }
}

// 添加宿舍
async function addDormitory() {
    const form = document.getElementById('addDormitoryForm');
    const formData = new FormData(form);
    
    const building = formData.get('building').trim().toUpperCase();
    const roomNumber = formData.get('roomNumber');
    const fullRoomNumber = building + roomNumber; // 自动生成完整编号，如A101
    
    const dormitoryData = {
        building: building,
        roomNumber: roomNumber,
        fullRoomNumber: fullRoomNumber,
        gender: formData.get('gender'),
        capacity: parseInt(formData.get('capacity')),
        description: formData.get('description')
    };
    
    try {
        showLoading(true);
        const response = await fetch('/api/dormitories', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify(dormitoryData)
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '添加宿舍失败');
        }
        
        showAlert('宿舍添加成功', 'success');
        bootstrap.Modal.getInstance(document.getElementById('addDormitoryModal')).hide();
        form.reset();
        loadDormitories();
    } catch (error) {
        console.error('添加宿舍失败:', error);
        showAlert(error.message || '添加宿舍失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 删除宿舍
async function deleteDormitory(dormitoryId, fullRoomNumber) {
    if (!confirm(`确定要删除宿舍 ${fullRoomNumber} 吗？\n\n注意：如果该宿舍已有学生分配，删除操作将失败。`)) {
        return;
    }
    
    try {
        showLoading(true);
        const response = await fetch(`/api/dormitories/${dormitoryId}`, {
            method: 'DELETE',
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '删除宿舍失败');
        }
        
        showAlert(`宿舍 ${fullRoomNumber} 删除成功`, 'success');
        loadDormitories();
    } catch (error) {
        console.error('删除宿舍失败:', error);
        showAlert(error.message || '删除宿舍失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 加载学生列表
async function loadStudents() {
    try {
        showLoading(true);
        const response = await fetch('/api/students', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('加载学生列表失败');
        }
        
        const students = await response.json();
        renderStudentsTable(students);
    } catch (error) {
        console.error('加载学生列表失败:', error);
        showAlert('加载学生列表失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 渲染学生表格
function renderStudentsTable(students) {
    const tbody = document.querySelector('#studentsTable tbody');
    tbody.innerHTML = '';
    
    students.forEach(student => {
        const row = document.createElement('tr');
        // 判断填表状态 - 如果有详细信息（如电话、兴趣爱好等）则认为已填表
        const hasDetailedInfo = student.phone || student.email || student.interests || 
                                student.sleepSchedule || student.gamingPreference || 
                                student.bathingFrequency || student.sportPreference || 
                                student.photographyPreference;
        const formStatus = hasDetailedInfo ? '已填' : '未填';
        const formStatusColor = hasDetailedInfo ? 'success' : 'warning';
        
        row.innerHTML = `
            <td>${student.name}</td>
            <td>${student.studentNumber}</td>
            <td><span class="badge bg-${student.gender === 'MALE' ? 'primary' : 'info'}">${student.gender === 'MALE' ? '男' : '女'}</span></td>
            <td>${student.className}</td>
            <td><span class="badge bg-${formStatusColor}">${formStatus}</span></td>
            <td><span class="badge bg-${getAssignmentStatusColor(student.assignmentStatus)}">${getAssignmentStatusText(student.assignmentStatus)}</span></td>
            <td>${student.roomNumber || '-'}</td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="viewStudent(${student.id})">
                    <i class="fas fa-eye"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteStudent(${student.id})">
                    <i class="fas fa-trash"></i>
                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// 获取分配状态颜色
function getAssignmentStatusColor(status) {
    switch(status) {
        case 'PENDING': return 'warning';
        case 'ASSIGNED': return 'info';
        case 'CONFIRMED': return 'success';
        default: return 'secondary';
    }
}

// 获取分配状态文本
function getAssignmentStatusText(status) {
    switch(status) {
        case 'PENDING': return '待分配';
        case 'ASSIGNED': return '已分配';
        case 'CONFIRMED': return '已确认';
        default: return status;
    }
}

// 加载分配结果
async function loadResults() {
    try {
        showLoading(true);
        const response = await fetch('/api/assignments/results', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('加载分配结果失败');
        }
        
        const results = await response.json();
        renderResultsTable(results);
    } catch (error) {
        console.error('加载分配结果失败:', error);
        showAlert('加载分配结果失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 渲染分配结果表格
function renderResultsTable(results) {
    const tbody = document.querySelector('#resultsTable tbody');
    tbody.innerHTML = '';
    
    results.forEach(result => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${result.batchName}</td>
            <td>${result.className}</td>
            <td><span class="badge bg-${result.gender === 'MALE' ? 'primary' : 'info'}">${result.gender === 'MALE' ? '男' : '女'}</span></td>
            <td>${new Date(result.createdAt).toLocaleString()}</td>
            <td><span class="badge bg-${getResultStatusColor(result.status)}">${getResultStatusText(result.status)}</span></td>
            <td>
                <button class="btn btn-sm btn-outline-primary" onclick="viewResult(${result.id})">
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

// 获取结果状态颜色
function getResultStatusColor(status) {
    switch(status) {
        case 'PENDING': return 'warning';
        case 'COMPLETED': return 'success';
        case 'FAILED': return 'danger';
        default: return 'secondary';
    }
}

// 获取结果状态文本
function getResultStatusText(status) {
    switch(status) {
        case 'PENDING': return '进行中';
        case 'COMPLETED': return '已完成';
        case 'FAILED': return '失败';
        default: return status;
    }
}

// 显示加载指示器
function showLoading(show) {
    const loading = document.getElementById('loadingIndicator');
    loading.style.display = show ? 'block' : 'none';
}

// 显示提示消息
function showAlert(message, type) {
    const alertContainer = document.getElementById('alertContainer');
    const alertId = 'alert-' + Date.now();
    
    const alertHtml = `
        <div id="${alertId}" class="alert alert-${type} alert-dismissible fade show" role="alert">
            <i class="fas fa-${type === 'success' ? 'check-circle' : type === 'danger' ? 'exclamation-circle' : 'info-circle'} me-2"></i>
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
    `;
    
    alertContainer.insertAdjacentHTML('beforeend', alertHtml);
    
    // 自动隐藏
    setTimeout(() => {
        const alert = document.getElementById(alertId);
        if (alert) {
            alert.remove();
        }
    }, 5000);
}

// 执行宿舍分配
async function executeAssignment() {
    const form = document.getElementById('assignmentForm');
    const formData = new FormData(form);
    
    // 处理可选宿舍号
    const availableDormitoriesStr = formData.get('availableDormitories');
    const availableDormitories = availableDormitoriesStr && availableDormitoriesStr.trim() 
        ? availableDormitoriesStr.split(',').map(d => d.trim()).filter(d => d)
        : [];
    
    const assignmentData = {
        batchName: formData.get('batchName'),
        className: formData.get('className'),
        gender: formData.get('gender'),
        availableDormitories: availableDormitories,
        useAiAnalysis: formData.get('useAiAnalysis') === 'on',
        aiPrompt: formData.get('aiPrompt')
    };
    
    try {
        showLoading(true);
        showAssignmentProgress(true);
        
        const response = await fetch('/api/assignments/perform', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify(assignmentData)
        });
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '宿舍分配失败');
        }
        
        const result = await response.json();
        showAssignmentResult(result);
        showAlert('宿舍分配完成！', 'success');
        
        // 自动导出Excel
        await exportAssignmentResult(result.batchId);
        
    } catch (error) {
        console.error('宿舍分配失败:', error);
        showAlert(error.message || '宿舍分配失败', 'danger');
    } finally {
        showLoading(false);
        showAssignmentProgress(false);
    }
}

// 导出分配结果
async function exportAssignmentResult(batchId) {
    try {
        const response = await fetch(`/api/export/assignment/${batchId}`, {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('导出失败');
        }
        
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `宿舍分配结果_${batchId}.xlsx`;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
        
        showAlert('分配结果已自动导出', 'info');
    } catch (error) {
        console.error('导出分配结果失败:', error);
        showAlert('导出分配结果失败', 'warning');
    }
}

// 显示分配进度
function showAssignmentProgress(show) {
    const progress = document.getElementById('assignmentProgress');
    progress.style.display = show ? 'block' : 'none';
}

// 显示分配结果
function showAssignmentResult(result) {
    const resultDiv = document.getElementById('assignmentResult');
    resultDiv.innerHTML = `
        <div class="alert alert-success">
            <h6><i class="fas fa-check-circle me-2"></i>分配完成</h6>
            <p class="mb-1"><strong>批次名称：</strong>${result.batchName}</p>
            <p class="mb-1"><strong>班级：</strong>${result.className}</p>
            <p class="mb-1"><strong>性别：</strong>${result.gender === 'MALE' ? '男' : '女'}</p>
            <p class="mb-1"><strong>分配学生数：</strong>${result.assignedStudents ? result.assignedStudents.length : 0}</p>
            <p class="mb-0"><strong>分配时间：</strong>${new Date(result.createdAt).toLocaleString()}</p>
        </div>
    `;
    resultDiv.style.display = 'block';
}

// 导出学生数据
async function exportStudents() {
    try {
        showLoading(true);
        const response = await fetch('/api/export/students/excel', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('导出失败');
        }
        
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `学生信息_${new Date().toISOString().split('T')[0]}.xlsx`;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
        
        showAlert('导出成功', 'success');
    } catch (error) {
        console.error('导出失败:', error);
        showAlert('导出失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 导出所有分配结果
async function exportAllResults() {
    try {
        showLoading(true);
        const response = await fetch('/api/export/assignment-results/excel', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!response.ok) {
            throw new Error('导出失败');
        }
        
        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `分配结果_${new Date().toISOString().split('T')[0]}.xlsx`;
        document.body.appendChild(a);
        a.click();
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
        
        showAlert('导出成功', 'success');
    } catch (error) {
        console.error('导出失败:', error);
        showAlert('导出失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 退出登录
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/login.html';
}

// 添加宿舍分配表单提交事件
document.addEventListener('DOMContentLoaded', function() {
    const assignmentForm = document.getElementById('assignmentForm');
    if (assignmentForm) {
        assignmentForm.addEventListener('submit', function(e) {
            e.preventDefault();
            executeAssignment();
        });
    }
});
