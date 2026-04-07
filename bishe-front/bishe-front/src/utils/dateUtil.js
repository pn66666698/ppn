/**
 * 日期格式化
 * @param {Date|String} date - 日期对象或日期字符串
 * @param {String} format - 格式（默认yyyy-MM-dd HH:mm:ss）
 * @returns {String} 格式化后的日期
 */
export function formatDate(date, format = "yyyy-MM-dd HH:mm:ss") {
    if (!date) return "";
    // 处理字符串类型日期
    if (typeof date === "string") {
        date = new Date(date.replace(/-/g, "/"));
    }
    // 日期对象无效
    if (isNaN(date.getTime())) return "";

    const o = {
        "M+": date.getMonth() + 1, // 月份
        "d+": date.getDate(), // 日
        "H+": date.getHours(), // 小时
        "m+": date.getMinutes(), // 分
        "s+": date.getSeconds(), // 秒
        "q+": Math.floor((date.getMonth() + 3) / 3), // 季度
        S: date.getMilliseconds(), // 毫秒
    };

    // 处理年
    if (/(y+)/.test(format)) {
        format = format.replace(
            RegExp.$1,
            (date.getFullYear() + "").substr(4 - RegExp.$1.length)
        );
    }

    // 处理月、日、时、分、秒
    for (const k in o) {
        if (new RegExp("(" + k + ")").test(format)) {
            format = format.replace(
                RegExp.$1,
                RegExp.$1.length === 1 ? o[k] : ("00" + o[k]).substr(("" + o[k]).length)
            );
        }
    }

    return format;
}