"use strict";function n(){let t="";const r="0123456789abcdef";for(let e=0;e<32;e++)(e===8||e===12||e===16||e===20)&&(t+="-"),t+=r[Math.floor(Math.random()*r.length)];return t}exports.generateUUID=n;
