// 学生界面JavaScript

let currentUser = null;
let authToken = null;
let studentData = null;

// 页面加载时初始化
document.addEventListener('DOMContentLoaded', function() {
    initializeAuth();
    loadStudentData();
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

// 加载学生数据
async function loadStudentData() {
    try {
        showLoading(true);
        
        // 首先获取用户信息
        const userResponse = await fetch('/api/auth/me', {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (!userResponse.ok) {
            throw new Error('获取用户信息失败');
        }
        
        const user = await userResponse.json();
        
        // 根据学号获取学生信息
        const studentResponse = await fetch(`/api/students/by-student-number/${user.username}`, {
            headers: {
                'Authorization': `Bearer ${authToken}`
            }
        });
        
        if (studentResponse.ok) {
            studentData = await studentResponse.json();
            
            // 如果学生信息已存在，检查是否已填写完整
            if (isStudentInfoComplete(studentData)) {
                showSuccessPage();
                return;
            } else {
                // 填充已存在的数据
                fillStudentForm(studentData);
            }
        } else {
            // 学生信息不存在，显示空白表单
            document.getElementById('studentNumber').value = user.username;
            // 尝试根据学号查找学生基本信息（包括班级）
            try {
                const studentInfoResponse = await fetch(`/api/students/by-student-number/${user.username}`, {
                    headers: {
                        'Authorization': `Bearer ${authToken}`
                    }
                });
                if (studentInfoResponse.ok) {
                    const studentInfo = await studentInfoResponse.json();
                    document.getElementById('className').value = studentInfo.className || '';
                }
            } catch (e) {
                console.log('无法获取学生班级信息');
            }
        }
        
    } catch (error) {
        console.error('加载学生数据失败:', error);
        showAlert('加载学生数据失败', 'danger');
    } finally {
        showLoading(false);
    }
}

// 检查学生信息是否完整
function isStudentInfoComplete(student) {
    return student.name && 
           student.studentNumber && 
           student.gender && 
           student.className &&
           student.sleepSchedule &&
           student.gamingPreference &&
           student.bathingFrequency &&
           student.sportPreference &&
           student.photographyPreference;
}

// 填充学生表单
function fillStudentForm(student) {
    document.getElementById('name').value = student.name || '';
    document.getElementById('studentNumber').value = student.studentNumber || '';
    document.getElementById('gender').value = student.gender || '';
    document.getElementById('className').value = student.className || '';
    document.getElementById('phone').value = student.phone || '';
    document.getElementById('email').value = student.email || '';
    document.getElementById('sleepSchedule').value = student.sleepSchedule || '';
    document.getElementById('bathingFrequency').value = student.bathingFrequency || '';
    document.getElementById('gamingPreference').value = student.gamingPreference || '';
    document.getElementById('sportPreference').value = student.sportPreference || '';
    document.getElementById('photographyPreference').value = student.photographyPreference || '';
    document.getElementById('interests').value = student.interests || '';
    document.getElementById('additionalInfo').value = student.additionalInfo || '';
}

// 提交学生信息表单
document.getElementById('studentForm').addEventListener('submit', async function(e) {
    e.preventDefault();
    
    const formData = new FormData(this);
    const studentData = {
        name: formData.get('name'),
        studentNumber: formData.get('studentNumber'),
        gender: formData.get('gender'),
        className: formData.get('className'),
        phone: formData.get('phone'),
        email: formData.get('email'),
        sleepSchedule: formData.get('sleepSchedule'),
        bathingFrequency: formData.get('bathingFrequency'),
        gamingPreference: formData.get('gamingPreference'),
        sportPreference: formData.get('sportPreference'),
        photographyPreference: formData.get('photographyPreference'),
        interests: formData.get('interests'),
        additionalInfo: formData.get('additionalInfo')
    };
    
    // 验证必填字段
    if (!studentData.name || !studentData.gender || !studentData.className) {
        showAlert('请填写所有必填字段', 'warning');
        return;
    }
    
    try {
        showLoading(true);
        
        let response;
        if (studentData && studentData.id) {
            // 更新现有学生信息
            response = await fetch(`/api/students/${studentData.id}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${authToken}`
                },
                body: JSON.stringify(studentData)
            });
        } else {
            // 创建新学生信息
            response = await fetch('/api/students', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${authToken}`
                },
                body: JSON.stringify(studentData)
            });
        }
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '提交失败');
        }
        
        showAlert('信息提交成功！', 'success');
        
        // 延迟显示成功页面
        setTimeout(() => {
            showSuccessPage();
        }, 1000);
        
    } catch (error) {
        console.error('提交学生信息失败:', error);
        showAlert(error.message || '提交失败，请重试', 'danger');
    } finally {
        showLoading(false);
    }
});

// 显示成功页面
function showSuccessPage() {
    document.getElementById('studentFormSection').style.display = 'none';
    document.getElementById('successSection').style.display = 'block';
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

// 退出登录
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/login.html';
}
