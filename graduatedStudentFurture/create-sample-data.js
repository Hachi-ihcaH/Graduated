/**
 * 在项目根目录运行: npm install xlsx && node create-sample-data.js
 * 会在当前目录生成 data.xlsx 示例文件。
 */
const fs = require('fs');
const path = require('path');

let XLSX;
try {
  XLSX = require('xlsx');
} catch (e) {
  console.error('请先安装 xlsx：npm install xlsx');
  process.exit(1);
}

const sampleData = [
  { '姓名': '张明', '毕业年份': '2024', '学位': '硕士', '去向类型': '就业', '毕业去向': '华为', '座右铭': '行胜于言' },
  { '姓名': '李华', '毕业年份': '2024', '学位': '博士', '去向类型': '深造', '毕业去向': '清华大学', '座右铭': '自强不息' },
  { '姓名': '王芳', '毕业年份': '2023', '学位': '硕士', '去向类型': '就业', '毕业去向': '腾讯', '座右铭': '' },
  { '姓名': '刘洋', '毕业年份': '2023', '学位': '博士', '去向类型': '深造', '毕业去向': 'MIT', '座右铭': 'Think different' },
  { '姓名': '陈静', '毕业年份': '2022', '学位': '硕士', '去向类型': '自主创业', '毕业去向': '某科技公司', '座右铭': '敢为人先' },
  { '姓名': '赵磊', '毕业年份': '2022', '学位': '博士', '去向类型': '深造', '毕业去向': '斯坦福大学', '座右铭': '' },
  { '姓名': '孙悦', '毕业年份': '2021', '学位': '硕士', '去向类型': '就业', '毕业去向': '阿里巴巴', '座右铭': '认真生活' },
];

const ws = XLSX.utils.json_to_sheet(sampleData);
const wb = XLSX.utils.book_new();
XLSX.utils.book_append_sheet(wb, ws, '毕业去向');

const outPath = path.join(__dirname, 'data.xlsx');
XLSX.writeFile(wb, outPath);

console.log('已生成 data.xlsx 到:', outPath);
