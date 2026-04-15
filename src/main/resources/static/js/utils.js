/**
 * 通用工具函数
 * Author:WJ
 * Date:2026/3/31
 */

// API 基础路径
const API_BASE = '/petition';

/**
 * 封装 AJAX 请求
 */
function ajaxRequest(options) {
    const defaultOptions = {
        type: 'GET',
        dataType: 'json',
        contentType: 'application/json',
        timeout: 60000,
        beforeSend: function() {
            // 显示加载动画（可选）
        },
        complete: function() {
            // 隐藏加载动画
        },
        error: function(xhr, textStatus, errorThrown) {
            let message = '请求失败';
            if (xhr.status === 404) {
                message = '请求的资源不存在';
            } else if (xhr.status === 500) {
                message = '服务器内部错误';
            } else if (xhr.status === 0) {
                message = '网络错误或超时';
            } else {
                try {
                    const response = JSON.parse(xhr.responseText);
                    message = response.message || message;
                } catch (e) {
                    message = xhr.responseText || message;
                }
            }
            $.messager.show({
                title: '错误',
                msg: '<span style="color:red;">' + message + '</span>',
                timeout: 3000,
                showType: 'slide'
            });
        }
    };
    
    const finalOptions = $.extend({}, defaultOptions, options);
    return $.ajax(finalOptions);
}

/**
 * GET 请求
 */
function httpGet(url, data, successCallback) {
    ajaxRequest({
        url: url,
        data: data,
        success: function(response) {
            if (successCallback) {
                successCallback(response);
            } else {
                handleResponse(response);
            }
        }
    });
}

/**
 * POST 请求
 */
function httpPost(url, data, successCallback) {
    ajaxRequest({
        url: url,
        type: 'POST',
        data: JSON.stringify(data),
        success: function(response) {
            if (successCallback) {
                successCallback(response);
            } else {
                handleResponse(response);
            }
        }
    });
}

/**
 * PUT 请求
 */
function httpPut(url, data, successCallback) {
    ajaxRequest({
        url: url,
        type: 'PUT',
        data: JSON.stringify(data),
        success: function(response) {
            if (successCallback) {
                successCallback(response);
            } else {
                handleResponse(response);
            }
        }
    });
}

/**
 * DELETE 请求
 */
function httpDelete(url, successCallback) {
    ajaxRequest({
        url: url,
        type: 'DELETE',
        success: function(response) {
            if (successCallback) {
                successCallback(response);
            } else {
                handleResponse(response);
            }
        }
    });
}

/**
 * 处理响应结果
 */
function handleResponse(response) {
    if (response && response.code === 200) {
        return response.data;
    } else {
        const message = response ? response.message : '操作失败';
        $.messager.show({
            title: '提示',
            msg: '<span style="color:' + (response && response.code === 200 ? 'green' : 'red') + ';">' + message + '</span>',
            timeout: 3000
        });
        return null;
    }
}

/**
 * 消息提示
 */
function showMessage(type, message) {
    const iconMap = {
        'info': 'icon-info',
        'success': 'icon-ok',
        'error': 'icon-no',
        'warning': 'icon-warning',
        'question': 'icon-question'
    };
    
    $.messager.show({
        title: type === 'success' ? '成功' : type === 'error' ? '错误' : '提示',
        msg: '<span style="color:' + (type === 'error' ? 'red' : type === 'success' ? 'green' : '#333') + ';">' + message + '</span>',
        timeout: 3000,
        showType: 'slide',
        icon: iconMap[type] || 'icon-info'
    });
}

/**
 * 确认对话框
 */
function confirm(message, callback) {
    $.messager.confirm('确认', message, function(r) {
        if (r) {
            callback();
        }
    });
}

/**
 * 格式化日期
 */
function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

/**
 * 格式化日期时间
 */
function formatDateTime(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hour = String(date.getHours()).padStart(2, '0');
    const minute = String(date.getMinutes()).padStart(2, '0');
    const second = String(date.getSeconds()).padStart(2, '0');
    return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
}

/**
 * 格式化持续时间（毫秒转秒）
 */
function formatDuration(ms) {
    const seconds = Math.floor(ms / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);
    
    if (hours > 0) {
        return `${hours}小时${minutes % 60}分钟${seconds % 60}秒`;
    } else if (minutes > 0) {
        return `${minutes}分钟${seconds % 60}秒`;
    } else {
        return `${seconds}秒`;
    }
}

/**
 * 表单验证
 */
function validateForm(formId) {
    const form = $(`#${formId}`);
    const inputs = form.find('input[required], select[required], textarea[required]');
    let isValid = true;
    
    inputs.each(function() {
        const value = $(this).val();
        if (!value || value.trim() === '') {
            $(this).textbox('isValid'); // 触发验证
            isValid = false;
        }
    });
    
    return isValid;
}

/**
 * 清空表单
 */
function clearForm(formId) {
    $(`#${formId}`).form('clear');
}

/**
 * 序列化对象
 */
function serializeObject(form) {
    const o = {};
    $.each(form.serializeArray(), function(index) {
        if (o[this['name']]) {
            if (!o[this['name']].push) {
                o[this['name']] = [o[this['name']]];
            }
            o[this['name']].push(this['value'] || '');
        } else {
            o[this['name']] = this['value'] || '';
        }
    });
    return o;
}

/**
 * 加载数据到表单
 */
function loadForm(formId, data) {
    $(`#${formId}`).form('load', data);
}
