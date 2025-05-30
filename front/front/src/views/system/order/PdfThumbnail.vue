<template>
  <div class="thumbnail-container" @click="openPdf">
    <!-- 使用 canvas 显示 PDF 缩略图 -->
    <canvas v-if="hasThumbnail" ref="thumbnailCanvas" class="thumbnail"></canvas>
    <!-- 默认缩略图 -->
    <img v-else src="/logo2.png" alt="Default Thumbnail" class="thumbnail" />
  </div>
</template>

<script lang="ts">
import { defineComponent, onMounted, ref } from 'vue';
import * as pdfjsLib from 'pdfjs-dist';

pdfjsLib.GlobalWorkerOptions.workerSrc = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/2.11.338/pdf.worker.min.js';

export default defineComponent({
  name: 'PdfThumbnail',
  props: {
    pdfUrl: {
      type: String,
      required: true
    }
  },
  setup(props) {
    const thumbnailCanvas = ref<HTMLCanvasElement | null>(null);
    const hasThumbnail = ref(false);

    // 生成缩略图
    const generateThumbnail = async () => {
      try {
        if (thumbnailCanvas.value) {
          const pdf = await pdfjsLib.getDocument(props.pdfUrl).promise;
          const page = await pdf.getPage(1); // 获取第一页作为缩略图
          const viewport = page.getViewport({ scale: 0.5 }); // 缩小比例
          const canvas = thumbnailCanvas.value;
          canvas.height = viewport.height;
          canvas.width = viewport.width;

          const context = canvas.getContext('2d');
          if (context) {
            await page.render({ canvasContext: context, viewport }).promise;
            hasThumbnail.value = true; // 标记成功生成了缩略图
          }
        }
      } catch (error) {
        console.error('Failed to generate PDF thumbnail:', error);
        hasThumbnail.value = false; // 如果失败，显示默认缩略图
      }
    };

    // 打开 PDF 文件
    const openPdf = () => {
      window.open(props.pdfUrl, '_blank');
    };

    onMounted(() => {
      generateThumbnail();
    });

    return {
      thumbnailCanvas,
      hasThumbnail,
      openPdf
    };
  }
});
</script>

<style scoped>
.thumbnail-container {
  cursor: pointer;
  width: 100px; /* 缩略图宽度 */
  height: auto;
}

.thumbnail {
  width: 100%;
  height: auto;
}
</style>
