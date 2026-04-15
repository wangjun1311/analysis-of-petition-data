/**
 * 信访数据管理主业务逻辑
 * Author:WJ
 * Date:2026/3/31
 */

/**
 * 初始化数据表格
 */
function initDataGrid() {
    $('#dgPetition').datagrid({
        url: API_BASE + '/list',
        queryParams: getQueryParams(),
        method: 'post',
        fitColumns: true,
        striped: true,
        rownumbers: true,
        singleSelect: true,
        pagination: true,
        pageSize: 20,
        pageList: [10, 20, 50, 100],
        toolbar: '#toolbar',
        loadFilter: function (res) {
            if (res){
                return {total: res.data.total, rows: res.data.records};
            }
            return {total: 0, rows: []};
        },
        onLoadSuccess: onDatagridLoad,
        onDblClickRow: onRowDoubleClick
    });
}

/**
 * 获取查询参数
 */
function getQueryParams() {
    return {
        number: $('#searchNumber').val(),
        name: $('#searchName').val(),
        date: $('#searchDate').val(),
        location: $('#searchLocation').val(),
        subject: $('#searchSubject').val(),
        appealL1: $('#searchAppealL1').val(),
        focusL1: $('#searchFocusL1').val()
    };
}

/**
 * 加载数据
 */
function loadDataGrid() {
    const params = getQueryParams();
    $('#dgPetition').datagrid('load', params);
}

/**
 * 数据加载成功回调
 */
function onDatagridLoad(data) {
    console.log('数据加载成功:', data.rows);
}

/**
 * 双击行事件
 */
function onRowDoubleClick(rowIndex, rowData) {
    viewDetail();
}



/**
 * 查看详情
 */
function viewDetail() {
    const row = $('#dgPetition').datagrid('getSelected');
    if (!row) {
        showMessage('warning', '请先选择一条记录');
        return;
    }
    openDetailDialog(row.id, true);
}


/**
 * 打开详情对话框
 */
function openDetailDialog(id, isEdit) {
    // 加载数据
    httpGet(API_BASE + '/' + id, {}, function(response) {
        if (response && response.code === 200) {
            const data = response.data;
            
            // 填充基本信息
            $('#detailId').val(data.id);
            $('#detailNumber').textbox('setValue', data.number || '');
            $('#detailContent').textbox('setValue', data.content || '');
            
            // 填充分析结果
            $('#detailSubject').textbox('setValue', data.subject || '');
            $('#detailAppealL1').textbox('setValue', data.appealL1 || '');
            $('#detailAppealL2').textbox('setValue', data.appealL2 || '');
            $('#detailAppealL3').textbox('setValue', data.appealL3 || '');
            $('#detailFocusL1').textbox('setValue', data.focusL1 || '');
            $('#detailFocusL2').textbox('setValue', data.focusL2 || '');
            $('#detailFocusL3').textbox('setValue', data.focusL3 || '');
            
            // 打开对话框
            $('#dlgDetail').dialog('open').dialog('setTitle', isEdit ? '✏️ 编辑信访信息' : '📋 信访详情');
        } else {
            showMessage('error', response ? response.message : '加载失败');
        }
    });
}


/**
 * 关闭详情对话框
 */
function closeDetailDialog() {
    $('#dlgDetail').dialog('close');
    clearForm('detailForm');
    clearForm('analysisForm');
}

/**
 * 保存详情
 */
function saveDetail() {
    const id = $('#detailId').val();
    if (!id) {
        showMessage('error', '缺少 ID 参数');
        return;
    }
    
    // 收集表单数据
    const data = {
        id: $('#detailId').val(),
        number: $('#detailNumber').val(),
        name: $('#detailName').val(),
        date: $('#detailDate').val(),
        location: $('#detailLocation').val(),
        violation: $('#detailViolation').val(),
        field: $('#detailField').val(),
        focus: $('#detailFocus').val(),
        content: $('#detailContent').val(),
        subject: $('#detailSubject').val(),
        appealL1: $('#detailAppealL1').val(),
        appealL2: $('#detailAppealL2').val(),
        appealL3: $('#detailAppealL3').val(),
        focusL1: $('#detailFocusL1').val(),
        focusL2: $('#detailFocusL2').val(),
        focusL3: $('#detailFocusL3').val()
    };
    
    // 验证必填字段
    if (!data.number || !data.content) {
        showMessage('warning', '编号和内容为必填项');
        return;
    }
    
    // 确认保存
    httpPut(API_BASE + '/' + id, data, function(response) {
        if (response && response.code === 200) {
            showMessage('success', '保存成功！');
            closeDetailDialog();
            loadDataGrid();
        } else {
            showMessage('error', response ? response.message : '保存失败');
        }
    });
}


/**
 * 搜索
 */
function search() {
    loadDataGrid();
}


// 页面加载完成后初始化
$(function() {
    // 初始化数据表格
    initDataGrid();
    
    // 绑定搜索按钮事件
    $('#btnSearch').on('click', search);
    
});
