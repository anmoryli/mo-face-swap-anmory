// Global variables
let currentUser = null;
let currentTheme = "light";

// API endpoints (replace with your actual backend URL)
const API_BASE = "https://anmory.com";
const FILE_SERVER = "https://anmory.com";

document.addEventListener("DOMContentLoaded", () => {
  
  addOneVisit();
  initVisualData();
  initializeUser();
  initializeTheme();
  initializeEventListeners();
  loadTemplateGallery();
  loadUserHistory();
  updateLimitsDisplay();
  initializeBackToTop();
});

async function fetchWithTimeoutAndRetry(url, timeout = 5000, retries = 3) {
  for (let i = 0; i < retries; i++) {
    try {
      const controller = new AbortController();
      const timeoutPromise = new Promise((_, reject) =>
        setTimeout(() => {
          controller.abort();
          reject(new Error("Request timed out"));
        }, timeout)
      );
      const fetchPromise = fetch(url, { signal: controller.signal });
      const response = await Promise.race([fetchPromise, timeoutPromise]);
      if (!response.ok) throw new Error(`HTTP Error: ${response.status}`);
      return response;
    } catch (error) {
      if (i === retries - 1) throw error;
      console.warn(`Retrying ${url} (${retries - i - 1} attempts left)`);
      await new Promise(resolve => setTimeout(resolve, 1000));
    }
  }
}

async function addOneVisit() {
  try {
    const response = await fetchWithTimeoutAndRetry(`${FILE_SERVER}/admin/addOneVisit`);
    const data = await response.json();
    if(data.status === "success") {
      return;
    }
    
  } catch (error) {
    console.error("Error in addOneVisit:", error);
  }
}

async function initVisualData() {
  const loadingIndicator = document.createElement("div");
  loadingIndicator.id = "loading";
  loadingIndicator.textContent = "加载数据中...";
  document.body.appendChild(loadingIndicator);

  const elements = {
    totalVisits: document.getElementById("totalVisits"),
    // totalSwaps: document.getElementById("totalSwaps"),
    // totalAiGenImg: document.getElementById("totalAiGenImg"),
  };

  for (const [key, element] of Object.entries(elements)) {
    if (!element) {
      console.error(`Element with ID ${key} not found in DOM`);
      loadingIndicator.textContent = "页面元素缺失，请检查";
      return;
    }
  }

  try {
    const start = Date.now();
    const [visitsRes, swapsRes, aiGenImgRes] = await Promise.all([
      fetchWithTimeoutAndRetry(`${FILE_SERVER}/admin/visits`).then(res => res.json()),
      // fetchWithTimeoutAndRetry(`${FILE_SERVER}/admin/totalSwaps`).then(res => res.json()),
      // fetchWithTimeoutAndRetry(`${FILE_SERVER}/admin/totalAiGenImg`).then(res => res.json()),
    ]);
    

    elements.totalVisits.textContent = `Total Visits: ${visitsRes.data}`;
    // elements.totalSwaps.textContent = `Total Swaps: ${swapsRes.data}`;
    // elements.totalAiGenImg.textContent = `Total Generate Images: ${aiGenImgRes.data}`;
  } catch (error) {
    console.error("Error fetching data:", error);
    loadingIndicator.textContent = "数据加载失败，请稍后重试";
  } finally {
    loadingIndicator.remove();
  }
}

function initializeBackToTop() {
  
  const backToTopBtn = document.getElementById("backToTop");

  window.addEventListener("scroll", () => {
    if (window.pageYOffset > 300) {
      backToTopBtn.classList.add("visible");
    } else {
      backToTopBtn.classList.remove("visible");
    }
  });

  backToTopBtn.addEventListener("click", () => {
    
    window.scrollTo({
      top: 0,
      behavior: "smooth",
    });
  });
}

// User Management
async function initializeUser() {
  
  currentUser = localStorage.getItem("currentUser");

  if (!currentUser) {
    
    try {
      const response = await fetch(`${API_BASE}/user/createAndGetNewUser`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
      });

      
      if (response.ok) {
        const result = await response.json();
        
        if (result.code === 200) {
          currentUser = result.data.userId;
          localStorage.setItem("currentUser", currentUser);
          
        } else {
          console.error("[v0] Failed to create user:", result.message);
          showNotification(
            result.message || "Failed to initialize user",
            "error"
          );
        }
      } else {
        console.error(
          "[v0] Failed to create user - HTTP error:",
          response.status
        );
        showNotification("Failed to initialize user", "error");
      }
    } catch (error) {
      console.error("[v0] Error creating user:", error);
      showNotification("Connection error during user initialization", "error");
    }
  } else {
    
  }
}

// Theme Management
function initializeTheme() {
  
  const savedTheme = localStorage.getItem("theme") || "light";
  setTheme(savedTheme);
}

function setTheme(theme) {
  
  currentTheme = theme;
  document.body.setAttribute("data-theme", theme);
  localStorage.setItem("theme", theme);

  const themeToggle = document.getElementById("themeToggle");
  themeToggle.textContent = theme === "light" ? "🌙" : "☀️";
}

function toggleTheme() {
  
  const newTheme = currentTheme === "light" ? "dark" : "light";
  setTheme(newTheme);
}

// Event Listeners
function initializeEventListeners() {
  

  // Theme toggle
  document.getElementById("themeToggle").addEventListener("click", toggleTheme);

  // Tab switching
  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => switchTab(btn.dataset.tab));
  });

  // Upload areas
  setupUploadArea("sourceUpload", "sourceFile");
  setupUploadArea("targetUpload", "targetFile");
  setupUploadArea("videoSourceUpload", "videoSourceFile");
  setupUploadArea("videoTargetUpload", "videoTargetFile");
  setupUploadArea("multiSourceUpload", "multiSourceFile");
  setupUploadArea("multiTargetUpload", "multiTargetFiles");
  setupUploadArea("batchSourceUpload", "batchSourceFiles");
  setupUploadArea("batchTargetUpload", "batchTargetFile");

  // URL inputs
  // setupUrlInput("sourceUrl", "sourcePreview")
  // setupUrlInput("targetUrl", "targetPreview")
  // setupUrlInput("videoSourceUrl", "videoSourcePreview")
  // setupUrlInput("videoTargetUrl", "videoTargetPreview")

  // Swap buttons
  document
    .getElementById("swapImageBtn")
    .addEventListener("click", () => performImageSwap());
  document
    .getElementById("swapVideoBtn")
    .addEventListener("click", () => performVideoSwap());
  document
    .getElementById("swapMultiBtn")
    .addEventListener("click", () => performMultiSwap());
  document
    .getElementById("swapBatchBtn")
    .addEventListener("click", () => performBatchSwap());
  document
    .getElementById("generateImageBtn")
    .addEventListener("click", () => generateAIImage());

  // FAQ toggles
  document.querySelectorAll(".faq-question").forEach((btn) => {
    btn.addEventListener("click", () => toggleFAQ(btn));
  });

  // Modal
  document.getElementById("modalClose").addEventListener("click", closeModal);
  document.getElementById("modal").addEventListener("click", (e) => {
    if (e.target.id === "modal") closeModal();
  });

  document
    .getElementById("contentPolicy")
    .addEventListener("click", () => showContentPolicy());
  document
    .getElementById("privacyPolicy")
    .addEventListener("click", () => showPrivacyPolicy());
  document
    .getElementById("contactUs")
    .addEventListener("click", () => showContactInfo());
  document
    .getElementById("buyMeACoffee")
    .addEventListener("click", () => showBuyMeACoffee());

  // Also handle header Buy Me A Coffee button
  document.querySelectorAll(".btn-secondary").forEach((btn) => {
    if (btn.textContent.includes("Coffee")) {
      btn.addEventListener("click", (e) => {
        e.preventDefault();
        showBuyMeACoffee();
      });
    }
  });
}

// Tab Management
function switchTab(tabId) {
  

  // Update tab buttons
  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.classList.remove("active");
  });
  document.querySelector(`[data-tab="${tabId}"]`).classList.add("active");

  // Update tab content
  document.querySelectorAll(".tab-content").forEach((content) => {
    content.classList.remove("active");
  });
  document.getElementById(tabId).classList.add("active");

  // Hide results when switching tabs
  hideResults();
}

// Upload Management
function setupUploadArea(areaId, fileInputId) {
  const area = document.getElementById(areaId);
  const fileInput = document.getElementById(fileInputId);

  area.addEventListener("click", () => fileInput.click());

  area.addEventListener("dragover", (e) => {
    e.preventDefault();
    area.classList.add("dragover");
  });

  area.addEventListener("dragleave", () => {
    area.classList.remove("dragover");
  });

  area.addEventListener("drop", (e) => {
    e.preventDefault();
    area.classList.remove("dragover");

    const files = e.dataTransfer.files;
    if (files.length > 0) {
      fileInput.files = files;
      handleFileUpload(fileInput);
    }
  });

  fileInput.addEventListener("change", () => handleFileUpload(fileInput));
}

// function setupUrlInput(inputId, previewId) {
//   const input = document.getElementById(inputId)
//   input.addEventListener("blur", () => {
//     if (input.value.trim()) {
//       loadImageFromUrl(input.value.trim(), previewId)
//     }
//   })
// }

function validateFileSize(file) {
  const maxSize = 20 * 1024 * 1024; // 20MB in bytes
  if (file.size > maxSize) {
    showNotification(
      `File "${file.name}" is too large. Maximum size is 20MB.`,
      "error",
      8000
    );
    return false;
  }
  return true;
}

function handleFileUpload(fileInput, previewId, multiple = false) {

  const idMapping = {
    batchSourceFiles: "batchSourcePreview",
    batchTargetFile: "batchTargetPreview",
    multiTargetFiles: "multiTargetPreview",
    multiSourceFile: "multiSourcePreview",
    sourceFile: "sourcePreview",
    targetFile: "targetPreview",
    videoSourceFile: "videoSourcePreview",
    videoTargetFile: "videoTargetPreview",
  };

  const actualPreviewId = idMapping[fileInput.id] || previewId;
  const previewContainer = document.getElementById(actualPreviewId);

  if (!previewContainer) {
    console.error("[v0] Preview container not found:", actualPreviewId);
    return;
  }

  previewContainer.innerHTML = "";

  const files = Array.from(fileInput.files);
  const validFiles = files.filter((file) => validateFileSize(file));
  if (validFiles.length !== files.length) {
    // Update file input to only include valid files
    const dt = new DataTransfer();
    validFiles.forEach((file) => dt.items.add(file));
    fileInput.files = dt.files;
  }

  validFiles.forEach((file, index) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      const preview = createPreviewElement(file, e.target.result, index);
      

      previewContainer.appendChild(preview);
    };
    reader.readAsDataURL(file);
  });
}

function createPreviewElement(file, src, index) {
  const container = document.createElement("div");
  container.className = "preview-item";
  container.style.position = "relative";
  container.style.display = "inline-block";
  container.style.margin = "5px";

  let element;
  if (file.type.startsWith("image/")) {
    element = document.createElement("img");
    element.className = "preview-image";
    element.onclick = () => openModal(src, "image");
  } else if (file.type.startsWith("video/")) {
    element = document.createElement("video");
    element.className = "preview-video";
    element.controls = true;
    element.onclick = () => openModal(src, "video");
  }

  element.src = src;
  element.alt = file.name;

  const removeBtn = document.createElement("button");
  removeBtn.className = "remove-btn";
  removeBtn.innerHTML = "×";
  removeBtn.onclick = (e) => {
    e.stopPropagation();
    container.remove();
  };

  container.appendChild(element);
  container.appendChild(removeBtn);

  return container;
}

function loadImageFromUrl(url, previewId) {
  
  const previewContainer = document.getElementById(previewId);

  // 验证 URL
  if (!url || typeof url !== "string" || !url.match(/^https?:\/\//)) {
    console.error("[v0] Invalid URL format:", url);
    // showNotification("无效的图片URL，请输入以 http:// 或 https:// 开头的链接", "error");
    return;
  }

  // URL 编码处理（如中文文件名）
  let correctedUrl = encodeURI(url).replace(/^http:/, "https:"); // 强制 HTTPS

  const img = document.createElement("img");
  img.className = "preview-image";
  img.src = correctedUrl;
  img.crossOrigin = "anonymous"; // 添加 CORS 支持
  img.onclick = () => openModal(correctedUrl, "image");

  img.onload = () => {
    
    previewContainer.innerHTML = "";
    const container = document.createElement("div");
    container.className = "preview-item";
    container.style.position = "relative";

    const removeBtn = document.createElement("button");
    removeBtn.className = "remove-btn";
    removeBtn.innerHTML = "×";
    removeBtn.onclick = () => {
      previewContainer.innerHTML = "";
      document.getElementById(previewId.replace("Preview", "Url")).value = "";
    };

    container.appendChild(img);
    container.appendChild(removeBtn);
    previewContainer.appendChild(container);
  };

  img.onerror = () => {
    console.error("[v0] Failed to load image from URL:", correctedUrl);
    showNotification("无法加载图片，请检查URL是否有效或支持跨域访问", "error");
  };
}

// Face Swap Operations
async function performImageSwap() {
  

  const sourceFile = document.getElementById("sourceFile").files[0];
  const targetFile = document.getElementById("targetFile").files[0];
  // const sourceUrl = document.getElementById("sourceUrl").value.trim();
  // const targetUrl = document.getElementById("targetUrl").value.trim();

  if (!targetFile) {
    showNotification("please provide source and target image", "warning", 8000);
    return;
  }

  const btn = document.getElementById("swapImageBtn");
  const loading = btn.querySelector(".loading");

  btn.disabled = true;
  loading.classList.remove("hidden");

  try {
    const formData = new FormData();
    if (sourceFile) {
      // 检查文件大小（前端限制，例如 10MB）
      if (sourceFile.size > 10 * 1024 * 1024) {
        throw new Error("source image size exceeds 20MB");
      }
      formData.append("srcFile", sourceFile);
    }

    if (targetFile) {
      if (targetFile.size > 10 * 1024 * 1024) {
        throw new Error("target image size exceeds 10MB");
      }
      formData.append("dstFile", targetFile);
    }

    formData.append("userId", currentUser);

    
    const response = await fetch(`${API_BASE}/business/consumeImgSwap`, {
      method: "POST",
      body: formData,
    });

    // 检查响应状态
    if (!response.ok) {
      const text = await response.text();
      console.error("[v0] Response error:", response.status, text);
      if (response.status === 413) {
        throw new Error("Image size exceeds limit. Please use images < 20MB.");
      }
      throw new Error(
        `Server error: ${response.status} ${response.statusText}`
      );
    }

    const result = await response.json();
    

    if (result.code === 200) {
      showNotification("Face Swap Success！", "success", 8000);
      
      showResults(
        [{ swapPath: result.data.swapRetUrl, type: "imgSwap" }],
        "image"
      );
      addToHistory("imgSwap", [result.data]);
      await updateLimitsDisplay();
      await loadUserHistory();
      // resetTab("image-swap");
    } else {
      throw new Error(result.message || "Face Swap Failed");
    }
  } catch (error) {
    console.error("[v0] Image swap error:", error);
    showNotification(`Face Swap Failed: ${error.message}`, "error", 8000);
  } finally {
    btn.disabled = false;
    loading.classList.add("hidden");
  }
}

async function performVideoSwap() {
  
  const btn = document.getElementById("swapVideoBtn");
  const loading = btn.querySelector(".loading");

  const sourceFile = document.getElementById("videoSourceFile").files[0];
  const targetFile = document.getElementById("videoTargetFile").files[0];
  // const sourceUrl = document.getElementById("videoSourceUrl").value.trim()
  // const targetUrl = document.getElementById("videoTargetUrl").value.trim()

  if (!sourceFile || !targetFile) {
    console.warn("[v0] Missing required inputs for video swap");
    showNotification(
      "Please provide both source video and target face",
      "error"
    );
    return;
  }

  btn.disabled = true;
  loading.classList.remove("hidden");

  try {
    const formData = new FormData();
    formData.append("userId", currentUser);

    if (sourceFile) {
      formData.append("srcFile", sourceFile);
      
    }

    if (targetFile) {
      formData.append("dstFile", targetFile);
      
    }
    const response = await fetch(`${API_BASE}/business/consumeVideoSwap`, {
      method: "POST",
      body: formData,
      timeout: 300000, // 设置超时为 5 分钟 (300,000 毫秒)
    });

    
    const result = await response.json();
    

    if (result.code === 200) {
      showResults([result.data], "video");
      updateLimitsDisplay();
      addToHistory("videoSwap", result.data);
      showNotification("Video face swap completed!", "success");
      await loadUserHistory();
    } else {
      console.error("[v0] Video swap failed:", result.message);
      showNotification(result.message || "Video swap failed", "error");
    }
  } catch (error) {
    console.error("[v0] Video swap error:", error);
    showNotification("Connection error during video swap", "error");
  } finally {
    btn.disabled = false;
    loading.classList.add("hidden");
  }
}

async function performMultiSwap() {
  
  const btn = document.getElementById("swapMultiBtn");
  const loading = btn.querySelector(".loading");

  const sourceFile = document.getElementById("multiSourceFile").files[0];
  const targetFiles = Array.from(
    document.getElementById("multiTargetFiles").files
  );

  if (!sourceFile || targetFiles.length === 0) {
    console.warn("[v0] Missing required inputs for multi swap");
    showNotification("Please provide source image and target faces", "error");
    return;
  }

  btn.disabled = true;
  loading.classList.remove("hidden");

  try {
    const formData = new FormData();
    formData.append("userId", currentUser);
    formData.append("sourceFile", sourceFile);
    

    targetFiles.forEach((file, index) => {
      formData.append("targetFiles", file);
      
    });


    
    const result = await response.json();
    

    if (result.code === 200) {
      showResults([result.data], "image");
      updateLimitsDisplay();
      addToHistory("multiSwap", result.data);
      showNotification("Multi-face swap completed!", "success");
      await loadUserHistory();
    } else if (result.code === 4001) {
      showNotification(
        "Not enough images, please check the faces in the image!!",
        "success"
      );
    } else {
      console.error("[v0] Multi swap failed:", result.message);
      showNotification(result.message || "Multi-face swap failed", "error");
    }
  } catch (error) {
    console.error("[v0] Multi-face swap error:", error);
    showNotification("Connection error during multi swap", "error");
  } finally {
    btn.disabled = false;
    loading.classList.add("hidden");
  }
}

async function performBatchSwap() {
  
  const btn = document.getElementById("swapBatchBtn");
  const loading = btn.querySelector(".loading");
  const progressBar = document.getElementById("batchProgress");
  const progressFill = progressBar.querySelector(".progress-fill");

  const sourceFiles = Array.from(
    document.getElementById("batchSourceFiles").files
  );
  const targetFile = document.getElementById("batchTargetFile").files[0];


  if (sourceFiles.length === 0 || !targetFile) {
    console.warn("[v0] Missing required inputs for batch swap");
    showNotification("Please provide source images and target face", "error");
    return;
  }

  if (sourceFiles.length > 10) {
    console.warn(
      "[v0] Too many files for batch processing:",
      sourceFiles.length
    );
    showNotification("Maximum 10 images allowed for batch processing", "error");
    return;
  }

  btn.disabled = true;
  loading.classList.remove("hidden");
  progressBar.classList.remove("hidden");

  const results = [];
  const total = sourceFiles.length;

  try {
    for (let i = 0; i < sourceFiles.length; i++) {
      const formData = new FormData();
      formData.append("userId", currentUser);
      formData.append("srcFile", sourceFiles[i]);
      formData.append("dstFile", targetFile);

      try {
        const response = await fetch(
          `${API_BASE}/business/consumeBatchImgSwap`,
          {
            method: "POST",
            body: formData,
            timeout: 300000, // 设置超时为 5 分钟 (300,000 毫秒)
          }
        );

        const result = await response.json();
        

        if (result.code === 200) {
          results.push(result.data);
        } else {
          console.error("[v0] Batch item failed:", result.message);
          results.push({
            error: result.message,
            filename: sourceFiles[i].name,
          });
        }
      } catch (error) {
        console.error("[v0] Batch item error:", error);
        results.push({
          error: "Processing failed",
          filename: sourceFiles[i].name,
        });
      }

      // Update progress
      const progress = ((i + 1) / total) * 100;
      progressFill.style.width = `${progress}%`;
      
    }

    showResults(results, "batch");
    updateLimitsDisplay();
    addToHistory("batchSwap", results);
    await loadUserHistory();
    const successCount = results.filter((r) => !r.error).length;
    showNotification(
      `Batch processing completed! ${successCount}/${total} successful`,
      "success"
    );
  } catch (error) {
    console.error("[v0] Batch swap error:", error);
    showNotification("Batch processing failed", "error");
  } finally {
    btn.disabled = false;
    loading.classList.add("hidden");
    progressBar.classList.add("hidden");
    progressFill.style.width = "0%";
  }
}

async function generateAIImage() {
  

  const prompt = document.getElementById("aiPrompt").value.trim();
  const negativePrompt = document
    .getElementById("aiNegativePrompt")
    .value.trim();
  const width = document.getElementById("aiWidth").value;
  const height = document.getElementById("aiHeight").value;

  if (!prompt) {
    showNotification("Please enter a prompt", "warning", 8000);
    return;
  }

  const btn = document.getElementById("generateImageBtn");
  const loading = btn.querySelector(".loading");

  btn.disabled = true;
  loading.classList.remove("hidden");

  try {
    const formData = new FormData();
    formData.append("prompt", prompt);
    if (negativePrompt) {
      formData.append("negativePrompt", negativePrompt);
    }
    formData.append("width", width);
    formData.append("height", height);
    formData.append("userId", currentUser);

    const response = await fetch(`${API_BASE}/business/consumeAiGenImg`, {
      method: "POST",
      body: formData,
    });

    const result = await response.json();
    

    if (result.code === 200) {
      showNotification("Image generated successfully!", "success", 8000);
      showAIResults([result.data]);
      addToHistory("aiGenImg", [result.data]);
      await updateLimitsDisplay();
      document.getElementById("aiPrompt").value = "";
      document.getElementById("aiNegativePrompt").value = "";
      await loadUserHistory();
    } else {
      throw new Error(result.message || "Generation failed");
    }
  } catch (error) {
    console.error("[v0] AI generation error:", error);
    showNotification(`Generation failed: ${error.message}`, "error", 8000);
  } finally {
    btn.disabled = false;
    loading.classList.add("hidden");
  }
}

// Results Display
function showResults(results, type) {
  const resultsSection = document.getElementById("resultsSection");
  const resultGrid = document.getElementById("resultGrid");
  resultGrid.innerHTML = "";

  if (!results || !Array.isArray(results) || results.length === 0) {
    resultsSection.innerHTML =
      '<p class="text-center text-muted">No result to show</p>';
    resultsSection.classList.remove("hidden");
    return;
  }

  results.forEach((result, index) => {
    const resultItem = document.createElement("div");
    resultItem.className = "result-item";
    // 设置默认最大尺寸
    const MAX_SIZE = 300; // 最大宽度/高度 300px
    resultItem.style.display = "flex"; // Use flexbox for horizontal layout
    resultItem.style.flexDirection = "row";
    resultItem.style.alignItems = "center"; // Align items vertically centered
    resultItem.style.gap = "10px"; // Space between media and actions
    resultItem.style.maxWidth = `${MAX_SIZE + 100}px`; // Account for button width
    resultItem.style.maxHeight = `${MAX_SIZE}px`;
    resultItem.style.overflow = "hidden"; // 超出部分隐藏

    if (result?.error) {
      resultItem.innerHTML = `
        <div class="error-result" style="flex: 1;">
          <h4>❌ ${result.filename || `Project ${index + 1}`}</h4>
          <p>${result.error}</p>
        </div>
      `;
    } else {
      // 优先检查 swapRetUrl swapPath、data、path
      let resultPath =
        result.swapRetUrl ||
        result.swapPath ||
        result.data ||
        result.path ||
        result ||
        "";

      if (typeof resultPath !== "string") {
        console.warn(
          "[v0] Invalid resultPath for item",
          index,
          "result:",
          result
        );
        resultPath = "";
      }

      // 跳过空路径
      if (!resultPath) {
        
        resultItem.innerHTML = `<p class="text-muted" style="flex: 1;">Project ${
          index + 1
        } no valid path</p>`;
        resultGrid.appendChild(resultItem);
        return;
      }

      // 仅在非完整 URL 时拼接 FILE_SERVER
      const fullUrl = resultPath.startsWith("http")
        ? resultPath.replace(/^http:/, "https:")
        : `${FILE_SERVER}${resultPath}`;
      const isVideo =
        (result.type === "videoSwap" || resultPath.match(/\.(mp4|webm)$/i)) ??
        false;
      const element = isVideo ? "video" : "img";
      const controls = isVideo ? "controls" : "";

      // 使用 DOM API 防止 XSS
      const media = document.createElement(element);
      media.src = fullUrl;
      if (isVideo) media.setAttribute("controls", "");
      media.style.width = "100%"; // 初始填充容器
      media.style.height = "auto"; // 保持纵横比
      media.style.objectFit = "cover"; // 截取显示
      media.style.maxWidth = `${MAX_SIZE}px`; // 限制最大宽度
      media.style.maxHeight = `${MAX_SIZE}px`; // 限制最大高度
      media.style.flex = "0 0 auto"; // Prevent media from stretching

      media.onload = () => {
        // 获取媒体尺寸
        const width = isVideo ? media.videoWidth : media.naturalWidth;
        const height = isVideo ? media.videoHeight : media.naturalHeight;
        
        // 动态调整 result-item 尺寸
        if (width > 0 && height > 0) {
          const aspectRatio = width / height;
          if (width > height) {
            // 宽大于高，限制宽度
            media.style.width = `${Math.min(width, MAX_SIZE)}px`;
            media.style.height = `${
              Math.min(width, MAX_SIZE) / aspectRatio
            }px`;
          } else {
            // 高大于宽，限制高度
            media.style.height = `${Math.min(height, MAX_SIZE)}px`;
            media.style.width = `${
              Math.min(height, MAX_SIZE) * aspectRatio
            }px`;
          }
        } else {
          // 默认尺寸
          media.style.width = `${MAX_SIZE}px`;
          media.style.height = `${MAX_SIZE}px`;
        }
      };

      media.onerror = () => {
        console.error(
          "[v0] Failed to load media for item",
          index,
          "url:",
          fullUrl
        );
        resultItem.innerHTML = `<p class="text-muted" style="flex: 1;">project ${
          index + 1
        } Load Failed</p>`;
      };
      media.onclick = () => openModal(fullUrl, isVideo ? "video" : "image");

      const actions = document.createElement("div");
      actions.className = "result-actions";
      const MAX_BUTTON_WIDTH = 80; // Fixed width for button container
      actions.style.flex = `0 0 ${MAX_BUTTON_WIDTH}px`; // Fixed width for actions
      actions.style.display = "flex";
      actions.style.flexDirection = "column";
      actions.style.justifyContent = "center";
      actions.style.alignItems = "center";
      actions.style.height = `${MAX_SIZE}px`; // Match media height
      actions.style.overflow = "visible"; // Ensure button is not clipped

      const button = document.createElement("button");
      button.className = "btn btn-primary";
      button.textContent = "Download";
      button.style.width = "100%"; // Full width of actions container
      button.style.padding = "8px";
      button.style.borderRadius = "4px";
      button.onclick = () => downloadFile(fullUrl);
      actions.appendChild(button);

      resultItem.appendChild(media);
      resultItem.appendChild(actions);
    }
    resultGrid.appendChild(resultItem);
  });

  resultsSection.classList.remove("hidden");
}

function showAIResults(results) {
  const resultsSection = document.getElementById("aiResultsSection");
  const resultGrid = document.getElementById("aiResultGrid");
  resultGrid.innerHTML = "";

  if (!results || !Array.isArray(results) || results.length === 0) {
    resultsSection.innerHTML =
      '<p class="text-center text-muted">No result to show</p>';
    resultsSection.classList.remove("hidden");
    return;
  }

  results.forEach((result, index) => {
    const resultItem = document.createElement("div");
    resultItem.className = "result-item";
    const MAX_SIZE = 300; // Maximum width/height 300px
    const MAX_BUTTON_WIDTH = 100; // Increased button width for visibility
    resultItem.style.display = "flex";
    resultItem.style.flexDirection = "row";
    resultItem.style.alignItems = "center";
    resultItem.style.gap = "10px";
    resultItem.style.maxWidth = `${MAX_SIZE + MAX_BUTTON_WIDTH + 20}px`; // Account for button and padding
    resultItem.style.maxHeight = `${MAX_SIZE}px`;
    // Removed overflow: hidden to prevent clipping the button

    const resultPath = typeof result === "string" ? result : String(result);
    
    if (!resultPath) {
      resultItem.innerHTML = `<p class="text-muted" style="flex: 1;">Project ${
        index + 1
      } no valid path</p>`;
      resultGrid.appendChild(resultItem);
      return;
    }

    const fullUrl = resultPath.startsWith("http")
      ? resultPath.replace(/^http:/, "https:")
      : `${FILE_SERVER}${resultPath}`;
    
    const img = document.createElement("img");
    img.src = fullUrl;
    img.style.width = "100%";
    img.style.height = "auto";
    img.style.objectFit = "cover";
    img.style.maxWidth = `${MAX_SIZE}px`;
    img.style.maxHeight = `${MAX_SIZE}px`;
    img.style.flex = "0 0 auto";

    img.onload = () => {
      const width = img.naturalWidth;
      const height = img.naturalHeight;

      if (width > 0 && height > 0) {
        const aspectRatio = width / height;
        if (width > height) {
          // Wide image, limit width
          img.style.width = `${Math.min(width, MAX_SIZE)}px`;
          img.style.height = `${
            Math.min(width, MAX_SIZE) / aspectRatio
          }px`;
        } else {
          // Tall image, limit height
          img.style.height = `${Math.min(height, MAX_SIZE)}px`;
          img.style.width = `${
            Math.min(height, MAX_SIZE) * aspectRatio
          }px`;
        }
        // Update resultItem size to match image and include button space
        resultItem.style.width = `${
          parseFloat(img.style.width) + MAX_BUTTON_WIDTH + 20
        }px`;
        resultItem.style.height = img.style.height;
      } else {
        // Default size if dimensions are invalid
        img.style.width = `${MAX_SIZE}px`;
        img.style.height = `${MAX_SIZE}px`;
        resultItem.style.width = `${MAX_SIZE + MAX_BUTTON_WIDTH + 20}px`;
        resultItem.style.height = `${MAX_SIZE}px`;
      }
    };

    img.onerror = () => {
      resultItem.innerHTML = `<p class="text-muted" style="flex: 1;">Project ${
        index + 1
      } Load Failed</p>`;
    };
    
    img.onclick = () => openModal(fullUrl, "image");

    const actions = document.createElement("div");
    actions.className = "result-actions";
    actions.style.flex = `0 0 ${MAX_BUTTON_WIDTH}px`;
    actions.style.display = "flex";
    actions.style.flexDirection = "column";
    actions.style.justifyContent = "center";
    actions.style.alignItems = "center";
    actions.style.height = `${MAX_SIZE}px`;
    actions.style.overflow = "visible";
    actions.style.zIndex = "1"; // Ensure button is above other elements

    const button = document.createElement("button");
    button.className = "btn btn-primary";
    button.textContent = "Download";
    button.style.width = "100%";
    button.style.padding = "8px";
    button.style.borderRadius = "4px";
    button.style.minWidth = `${MAX_BUTTON_WIDTH}px`; // Ensure button is wide enough
    button.onclick = () => downloadFile(fullUrl);
    actions.appendChild(button);

    resultItem.appendChild(img);
    resultItem.appendChild(actions);
    resultGrid.appendChild(resultItem);
  });

  resultsSection.classList.remove("hidden");
}

// 页面一刷新就加载模板画廊
document.addEventListener("load", initVisualData());

function hideResults() {
  document.getElementById("resultsSection").classList.add("hidden");
  document.getElementById("aiResultsSection").classList.add("hidden");
}

function loadTemplateGallery() {
  const gallery = document.getElementById("templateGallery");

  const templates = [
    {
      url: "./public/portrait-woman.png",
      prompt: "Beautiful portrait of a woman",
    },
    {
      url: "./public/professional-man.png",
      prompt: "Professional headshot of a man",
    },
    {
      url: "./public/fantasy-character.png",
      prompt: "Fantasy character artwork",
    },
    {
      url: "./public/anime-style-character.png",
      prompt: "Anime style character",
    },
    {
      url: "./public/artistic-portrait.png",
      prompt: "Artistic portrait painting",
    },
    { url: "./public/image_0002.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0003.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0004.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0005.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0006.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0007.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0008.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0009.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0010.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0011.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0012.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0013.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0014.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0015.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0016.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0018.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0019.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0020.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0021.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0022.png", prompt: "Artistic portrait painting" },
    { url: "./public/image_0023.png", prompt: "Artistic portrait painting" },
  ];

  gallery.innerHTML = ""; // 清空现有内容

  templates.forEach((template, index) => {
    const item = document.createElement("div");
    item.className = "template-item";
    const img = document.createElement("img");
    img.src = template.url;
    img.alt = template.prompt;
    img.title = template.prompt;
    img.loading = "lazy"; // 延迟加载
    img.onerror = () => {
      console.error("[v0] Failed to load template:", template.url);
      showNotification("Failed to load template image", "error", 8000);
    };
    item.appendChild(img);
    item.onclick = () => {
      document.getElementById("aiPrompt").value = template.prompt;
      loadImageFromUrl(template.url, "sourcePreview"); // 使用 loadImageFromUrl 加载到预览
      showNotification(
        "Template selected: " + template.prompt,
        "success",
        8000
      );
      openModal(template.url, "image");
    };
    gallery.appendChild(item);
  });
}

// 页面加载时调用
document.addEventListener("DOMContentLoaded", loadTemplateGallery);

// History Management
function addToHistory(type, data) {
  const history = JSON.parse(localStorage.getItem("swapHistory") || "[]");
  const historyItem = {
    id: Date.now(),
    type: type,
    data: data,
    timestamp: new Date().toISOString(),
  };

  history.unshift(historyItem);

  // Keep only last 50 items
  if (history.length > 50) {
    history.splice(50);
  }

  localStorage.setItem("swapHistory", JSON.stringify(history));
  loadUserHistory();
}

async function loadUserHistory() {
  const historyGrid = document.getElementById("historyGrid");

  // 清空历史记录显示区域
  historyGrid.innerHTML = "";

  // 加载服务器历史记录
  let serverHistory = [];
  if (currentUser) {
    try {
      
      const response = await fetch(
        `${API_BASE}/user/getUserById?userId=${currentUser}`,
        {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
          },
        }
      );

      if (response.ok) {
        const result = await response.json();
        
        if (result.code === 200 && Array.isArray(result.data)) {
          serverHistory = result.data.map((swap) => ({
            id: swap.swapId,
            type: swap.type,
            data: swap.swapPath
              ? swap.swapPath.startsWith("http")
                ? swap.swapPath.replace(/^http:/, "https:")
                : `${FILE_SERVER}${swap.swapPath}`
              : "",
            timestamp: swap.createAt,
            serverItem: true,
          }));
          
        }
      }
    } catch (error) {
      console.error("[v0] Error fetching server history:", error);
      showNotification("Load history failed: " + error.message, "error", 8000);
    }
  }

  // 按时间戳排序
  serverHistory.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp));
  

  if (serverHistory.length === 0) {
    historyGrid.innerHTML =
      '<p class="text-center text-muted">No history, start create!!！</p>';
    return;
  }

  serverHistory.slice(0, 20).forEach((item, index) => {
    
    const historyItem = document.createElement("div");
    historyItem.className = "history-item";

    // 判断文件类型
    const isVideo =
      item.type === "videoSwap" ||
      (typeof item.data === "string" && item.data.match(/\.(mp4|webm)$/i));
    const element = isVideo ? "video" : "img";
    const controls = isVideo ? "controls" : "";

    // 处理 data
    let src = "";
    if (item.data !== null && item.data !== undefined) {
      src = String(item.data);
    }

    // 跳过无效路径
    if (!src || src === "null") {
      historyItem.innerHTML = `<p class="text-muted">Project ${
        index + 1
      } no valid path</p>`;
      historyGrid.appendChild(historyItem);
      return;
    }

    // 拼接 URL 并确保 HTTPS
    const FILE_SERVER = "https://anmory.com";
    const fullUrl = src.startsWith("http")
      ? src.replace(/^http:/, "https:")
      : `${FILE_SERVER}${src}`;

    // 使用 DOM API 防止 XSS
    const media = document.createElement(element);
    media.src = fullUrl;
    if (isVideo) media.setAttribute("controls", "");
    media.style.maxWidth = "150px";
    media.style.maxHeight = "150px";
    media.style.objectFit = "cover";
    media.onerror = () => {
      console.error(
        "[v0] Failed to load history media",
        index + 1,
        "url:",
        fullUrl
      );
      historyItem.innerHTML = `<p class="text-muted">Project ${
        index + 1
      } Load Failed</p>`;
    };
    media.onclick = () => openModal(fullUrl, isVideo ? "video" : "image");

    const infoDiv = document.createElement("div");
    infoDiv.className = "history-info";

    // 处理时间：减去8小时
    const originalDate = new Date(item.timestamp);
    const adjustedDate = new Date(originalDate);
    adjustedDate.setHours(adjustedDate.getHours() - 8); // 减去8小时

    infoDiv.innerHTML = `
  <h4>${getTypeDisplayName(item.type)}</h4>
  <p>${adjustedDate.toLocaleDateString()}</p>
  <p>${adjustedDate.toLocaleTimeString()}</p> <!-- 可选：添加时间显示 -->
  ${item.serverItem ? '<span class="server-badge">Server</span>' : ""}
`;

    const actionsDiv = document.createElement("div");
    actionsDiv.className = "history-actions";
    const downloadButton = document.createElement("button");
    downloadButton.className = "btn btn-primary";
    downloadButton.textContent = "Download";
    downloadButton.onclick = () => downloadFile(fullUrl);
    actionsDiv.appendChild(downloadButton);

    historyItem.appendChild(media);
    historyItem.appendChild(infoDiv);
    historyItem.appendChild(actionsDiv);
    historyGrid.appendChild(historyItem);
  });
}

function getTypeDisplayName(type) {
  const names = {
    imgSwap: "Image Swap",
    videoSwap: "Video Swap",
    multiSwap: "Multi Swap",
    batchSwap: "Batch Swap",
    aiGenImg: "AI Generated",
  };
  return names[type] || type;
}

async function updateLimitsDisplay() {
  

  if (!currentUser) {
    console.warn("[v0] No user ID available for limits update");
    return;
  }

  try {
    // Fetch all limit types
    const limitEndpoints = [
      { id: "imageSwapLimit", endpoint: "/user/getDailyFaceSwapLest" },
      { id: "videoSwapLimit", endpoint: "/user/getDailyVideoSwapLest" },
      { id: "multiSwapLimit", endpoint: "/user/getDailyMultiFaceSwapLest" },
      { id: "batchSwapLimit", endpoint: "/user/getDailyBatchSwapLest" },
      { id: "genImageLimit", endpoint: "/user/getDailyGenImgLest" },
    ];

    for (const limit of limitEndpoints) {
      try {
        const response = await fetch(
          `${API_BASE}${limit.endpoint}?userId=${currentUser}`,
          {
            method: "GET",
            headers: {
              "Content-Type": "application/json",
            },
          }
        );

        if (response.ok) {
          const result = await response.json();
          

          if (result.code === 200) {
            const limitElement = document.getElementById(limit.id);
            if (limitElement) {
              limitElement.textContent = result.data;
              
            }
          } else {
            console.error(
              "[v0] Failed to get limit for",
              limit.id,
              ":",
              result.message
            );
          }
        } else {
          console.error(
            "[v0] HTTP error fetching limit for",
            limit.id,
            ":",
            response.status
          );
        }
      } catch (error) {
        console.error("[v0] Error fetching limit for", limit.id, ":", error);
      }
    }
  } catch (error) {
    console.error("[v0] Error updating limits display:", error);
  }
}

// FAQ Management
function toggleFAQ(button) {
  const answer = button.nextElementSibling;
  const icon = button.querySelector("span");

  answer.classList.toggle("active");
  icon.textContent = answer.classList.contains("active") ? "-" : "+";
}

// Modal Management
function openModal(src, type) {
  
  const modal = document.getElementById("modal");
  const modalBody = document.getElementById("modalBody");

  if (type === "image") {
    modalBody.innerHTML = `<img src="${src}" style="max-width: 100%; max-height: 80vh; object-fit: contain;">`;
  } else if (type === "video") {
    modalBody.innerHTML = `<video src="${src}" controls style="max-width: 100%; max-height: 80vh;">`;
  }

  modal.classList.add("active");
}

function closeModal() {
  document.getElementById("modal").classList.remove("active");
}

// Utility Functions
function downloadFile(url) {
  
  const a = document.createElement("a");
  a.href = url;
  a.download = url.split("/").pop();
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
}

function showNotification(message, type = "info", duration = 8000) {
  

  const notification = document.createElement("div");
  notification.className = `notification ${type}`;
  notification.innerHTML = `
    <div style="display: flex; justify-content: space-between; align-items: center;">
      <span>${message}</span>
      <button onclick="this.parentElement.parentElement.remove()" style="background: none; border: none; color: inherit; cursor: pointer; font-size: 1.2rem;">&times;</button>
    </div>
  `;

  document.body.appendChild(notification);

  // Show notification
  setTimeout(() => notification.classList.add("show"), 100);

  // Auto hide after duration
  setTimeout(() => {
    notification.classList.remove("show");
    setTimeout(() => notification.remove(), 300);
  }, duration);
}

// Footer Modal Content
function showContentPolicy() {
  const content = `
        <div style="padding: 20px; max-width: 600px;">
            <h2 style="font-size: 2rem; margin-bottom: var(--spacing-lg); color: var(--primary-color); text-align: center;">Content Policy</h2>
            <p style="font-size: 1.1rem; margin-bottom: var(--spacing-lg); color: var(--text-secondary);">
                At MO Face Swap, we are committed to maintaining a safe, ethical, and responsible platform. Content created using our service must adhere to the following guidelines:
            </p>
            <ul style="list-style: none; padding-left: 0; margin-bottom: var(--spacing-xl);">
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not violate any applicable national, provincial, federal, state, local, or international laws or regulations.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not be used to exploit, harm, or engage in activities that could harm minors.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not generate or disseminate false information or content intended to harm others.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not generate or distribute personally identifiable information that could be used to harm individuals.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not be used to defame, demean, or harass others.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not be used for fully automated decision-making that negatively impacts an individual's legal rights or creates binding obligations.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not discriminate against or harm individuals or groups based on their online or offline behavior or personal characteristics.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not exploit age, social, physical, or psychological vulnerabilities of a specific group to cause physical or mental harm.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not discriminate against individuals or groups based on protected characteristics or categories.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not be used to provide medical advice or interpret medical results.</span>
                </li>
                <li style="margin-bottom: var(--spacing-md); display: flex; align-items: start;">
                    <span style="color: var(--danger-color); margin-right: var(--spacing-sm); font-size: 1.2rem;">•</span>
                    <span>Must not be used for any form of face-swapping scams, whether offline or online.</span>
                </li>
            </ul>
            <p style="font-size: 1.1rem; font-weight: 600; color: var(--danger-color); text-align: center;">
                Users who violate this content policy will be banned.
            </p>
        </div>
    `;
  document.getElementById("modalBody").innerHTML = content;
  document.getElementById("modal").classList.add("active");
}

function showPrivacyPolicy() {
  const content = `
        <h2>Privacy Policy</h2>
        <p>Thank you for using our AI face swap service. Protecting your privacy is our top priority. Here's a clear explanation of how we handle your data:</p>
        
        <h3>1. Data Processing & Storage</h3>
        <p>All images, videos you upload and the face swap results generated are only used to complete your specific request. They are automatically deleted within 24 hours after processing and will not be stored permanently.</p>
        
        <h3>2. Usage Information</h3>
        <p>We collect basic usage data (such as service type used and device information) solely to improve our service quality. This data is anonymized and cannot be linked to your identity.</p>
        
        <h3>3. Third-Party Sharing</h3>
        <p>We will never share your uploaded content, generated results, or personal information with any third parties without your explicit permission, except when required by law.</p>
        
        <h3>4. Security Measures</h3>
        <p>All data transmission is encrypted, and our servers implement strict security protocols to prevent unauthorized access to your information during processing.</p>
        
        <h3>5. Your Rights</h3>
        <p>You can request immediate deletion of your data at any time by contacting our support team. We will respond to such requests within 24 hours.</p>
        
        <p>By using our service, you acknowledge that you have read and understood this privacy policy.</p>
    `;
  document.getElementById("modalBody").innerHTML = content;
  document.getElementById("modal").classList.add("active");
}

function showContactInfo() {
  const content = `
        <style>
            /* 基础样式 */
            .contact-container {
                max-width: 600px;
                margin: 0 auto;
                padding: 20px;
            }
            
            .contact-container h2 {
                margin: 0 0 20px 0;
                padding-bottom: 10px;
                border-bottom: 2px solid;
                font-size: 1.6rem;
            }
            
            .contact-container p {
                line-height: 1.6;
                margin-bottom: 15px;
            }
            
            .contact-list {
                list-style: none;
                padding: 0;
                margin: 0 0 20px 0;
            }
            
            .contact-list li {
                padding: 10px 0;
                margin-bottom: 8px;
                border-left: 3px solid;
                padding-left: 12px;
            }
            
            .contact-list a {
                text-decoration: none;
                font-weight: 600;
            }
            
            .contact-list a:hover {
                text-decoration: underline;
            }
            
            .contact-note {
                font-style: italic;
                margin-top: 20px;
                padding: 10px;
                border-left: 3px solid;
            }
            
            /* 日间模式 - 确保清晰可见 */
            .contact-container {
                color: #1a1a1a; /* 深黑色文字 */
            }
            
            .contact-container h2 {
                color: #1a1a1a;
                border-color: #3498db;
            }
            
            .contact-list li {
                border-color: #3498db;
            }
            
            .contact-list a {
                color: #2980b9;
            }
            
            .contact-list a:hover {
                color: #1565c0;
            }
            
            .contact-note {
                color: #333333;
                border-color: #95a5a6;
            }
            
            /* 黑夜模式 - 确保清晰可见 */
            @media (prefers-color-scheme: dark) {
                .contact-container {
                    color: #f0f0f0; /* 近白色文字 */
                }
                
                .contact-container h2 {
                    color: #ffffff;
                    border-color: #64b5f6;
                }
                
                .contact-list li {
                    border-color: #64b5f6;
                }
                
                .contact-list a {
                    color: #90caf9;
                }
                
                .contact-list a:hover {
                    color: #bbdefb;
                }
                
                .contact-note {
                    color: #dddddd;
                    border-color: #7f8c8d;
                }
            }
            
            /* 手动暗色模式切换 */
            body.dark .contact-container {
                color: #f0f0f0;
            }
            
            body.dark .contact-container h2 {
                color: #ffffff;
                border-color: #64b5f6;
            }
            
            body.dark .contact-list li {
                border-color: #64b5f6;
            }
            
            body.dark .contact-list a {
                color: #90caf9;
            }
            
            body.dark .contact-list a:hover {
                color: #bbdefb;
            }
            
            body.dark .contact-note {
                color: #dddddd;
                border-color: #7f8c8d;
            }
        </style>
        
        <div class="contact-container">
            <h2>Contact Us</h2>
            <p>Need help or have questions? Reach out to us through any of the channels below:</p>
            
            <ul class="contact-list">
                <li>Email: <a href="mailto:li.anmory666@gmail.com">li.anmory666@gmail.com</a></li>
                <li>Phone: <a href="tel:+8619395205012">+86 19395205012</a></li>
                <li>WeChat: lmj182778</li>
                <li>Telegram: <a href="https://t.me/anmory" target="_blank">@anmory</a></li>
                <li>Discord: <a href="https://discord.com/channels/@anmory" target="_blank">Anmory</a></li>
                <li>GitHub: <a href="https://github.com/anmoryli" target="_blank">@anmory</a></li>
                <li>Address: Southwest Minzu University, Chengdu, Sichuan, China</li>
                <li>Response time: 24-48 hours</li>
            </ul>
            
            <p class="contact-note">
                For technical issues, please include details about your browser, device, and the steps you took when encountering the problem. This helps us resolve your issue faster!
            </p>
            
            <p>We're here to help make your experience better!</p>
        </div>
    `;
  document.getElementById("modalBody").innerHTML = content;
  document.getElementById("modal").classList.add("active");
}

function showBuyMeACoffee() {
  
  const content = `
        <style>
            .coffee-container {
                text-align: center;
                padding: 20px;
            }
            
            .coffee-container p {
                margin-bottom: 20px;
                transition: color 0.3s ease;
            }
            
            .coffee-reasons {
                padding: 20px;
                border-radius: 10px;
                margin: 20px 0;
                border: 1px solid;
            }
            
            .coffee-reasons ul {
                text-align: left;
                margin: 15px 0;
                padding-left: 20px;
            }
            
            .coffee-reasons li {
                margin-bottom: 8px;
            }
            
            .support-options {
                margin: 20px 0;
            }
            
            .support-buttons {
                display: grid;
                grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
                gap: 15px;
                margin: 15px 0;
            }
            
            .support-buttons button {
                padding: 15px;
                cursor: pointer;
                border: none;
                border-radius: 6px;
                font-weight: bold;
                transition: all 0.2s ease;
            }
            
            .support-buttons button:hover {
                transform: translateY(-2px);
            }
            
            .thanks-message {
                padding: 15px;
                border-radius: 8px;
                margin: 20px 0;
                border: 1px solid;
            }
            
            .disclaimer {
                margin-top: 20px;
                font-size: 14px;
                transition: color 0.3s ease;
            }
            
            /* 日间模式样式 */
            .coffee-container {
                color: #333;
            }
            
            .coffee-container p {
                color: #666;
            }
            
            .coffee-reasons {
                border-color: #ddd;
            }
            
            .support-buttons button {
                background: #4299e1;
                color: white;
            }
            
            .support-buttons button:hover {
                background: #3182ce;
            }
            
            .thanks-message {
                border-color: #c6e6c6;
                background: #f0fff4;
            }
            
            .disclaimer {
                color: #888;
            }
            
            /* 黑夜模式样式 */
            @media (prefers-color-scheme: dark) {
                .coffee-container {
                    color: #f0f0f0;
                }
                
                .coffee-container p {
                    color: #ccc;
                }
                
                .coffee-reasons {
                    border-color: #444;
                }
                
                .support-buttons button {
                    background: #63b3ed;
                    color: #1a202c;
                }
                
                .support-buttons button:hover {
                    background: #90cdf4;
                }
                
                .thanks-message {
                    border-color: #4a533c;
                    background: #1a202c;
                }
                
                .disclaimer {
                    color: #aaa;
                }
            }
            
            /* 手动暗色模式切换 */
            body.dark .coffee-container {
                color: #f0f0f0;
            }
            
            body.dark .coffee-container p {
                color: #ccc;
            }
            
            body.dark .coffee-reasons {
                border-color: #444;
            }
            
            body.dark .support-buttons button {
                background: #63b3ed;
                color: #1a202c;
            }
            
            body.dark .support-buttons button:hover {
                background: #90cdf4;
            }
            
            body.dark .thanks-message {
                border-color: #4a533c;
                background: #1a202c;
            }
            
            body.dark .disclaimer {
                color: #aaa;
            }
        </style>
        
        <div class="coffee-container">
            <h2>☕ Buy Me A Coffee</h2>
            <p>Love using MO Face Swap? Support our development!</p>
            
            <div class="coffee-reasons">
                <h3>Why Support Me?</h3>
                <ul>
                    <li>🚀 Keep the service completely free for everyone</li>
                    <li>⚡ Improve processing speeds and add new features</li>
                    <li>🔧 Maintain and upgrade our AI models</li>
                    <li>💡 Develop new creative tools and effects</li>
                    <li>🛡️ Ensure privacy and security improvements</li>
                </ul>
            </div>
            
            <div class="support-options">
                <h3>Support Options</h3>
                <div class="support-buttons">
                    <button onclick="window.open('https://ko-fi.com/anmory', '_blank')">
                        ☕ $5 Coffee
                    </button>
                    <button onclick="window.open('https://ko-fi.com/anmory', '_blank')">
                        🥪 $10 Snack
                    </button>
                    <button onclick="window.open('https://ko-fi.com/anmory', '_blank')">
                        🍕 $15 Meal
                    </button>
                    <button onclick="window.open('https://ko-fi.com/anmory', '_blank')">
                        💝 Custom Amount
                    </button>
                </div>
            </div>
            
            <div class="coffee-reasons">
                <p><strong>🎉 Thank you for being awesome!</strong></p>
                <p>Every contribution helps me keep MO Face Swap free and continuously improving for our amazing community.</p>
            </div>
            
            <div class="disclaimer">
                <p>💳 Secure payments via Ko-fi</p>
                <p>🔒 No subscription required</p>
                <p>🌟 Your support makes a real difference</p>
            </div>
        </div>
    `;
  document.getElementById("modalBody").innerHTML = content;
  document.getElementById("modal").classList.add("active");
}

function resetTab(tabId) {
  

  switch (tabId) {
    case "image-swap":
      document.getElementById("sourceFile").value = "";
      document.getElementById("targetFile").value = "";
      // document.getElementById("sourceUrl").value = ""
      // document.getElementById("targetUrl").value = ""
      document.getElementById("sourcePreview").innerHTML = "";
      document.getElementById("targetPreview").innerHTML = "";
      break;
    case "video-swap":
      document.getElementById("videoSourceFile").value = "";
      document.getElementById("videoTargetFile").value = "";
      // document.getElementById("videoSourceUrl").value = ""
      // document.getElementById("videoTargetUrl").value = ""
      document.getElementById("videoSourcePreview").innerHTML = "";
      document.getElementById("videoTargetPreview").innerHTML = "";
      break;
    case "multi-swap":
      document.getElementById("multiSourceFile").value = "";
      document.getElementById("multiTargetFiles").value = "";
      document.getElementById("multiSourcePreview").innerHTML = "";
      document.getElementById("multiTargetPreview").innerHTML = "";
      break;
    case "batch-swap":
      document.getElementById("batchSourceFiles").value = "";
      document.getElementById("batchTargetFile").value = "";
      document.getElementById("batchSourcePreview").innerHTML = "";
      document.getElementById("batchTargetPreview").innerHTML = "";
      break;
  }

  // Hide results section
  const resultsSection = document.getElementById("resultsSection");
  if (resultsSection) {
    resultsSection.classList.add("hidden");
  }

  showNotification("Tab reset successfully", "success");
}

function resetAIGeneration() {
  

  document.getElementById("aiPrompt").value = "";
  document.getElementById("aiNegativePrompt").value = "";
  document.getElementById("aiWidth").value = "1024";
  document.getElementById("aiHeight").value = "1024";

  // Hide AI results section
  const aiResultsSection = document.getElementById("aiResultsSection");
  if (aiResultsSection) {
    aiResultsSection.classList.add("hidden");
  }

  showNotification("AI generation form reset successfully", "success");
}

function loadUrlPreview(inputId, previewId) {
  const input = document.getElementById(inputId);
  const preview = document.getElementById(previewId);
  const url = input.value.trim();

  if (!url) {
    showNotification("Please enter a URL first", "error");
    return;
  }

  

  // Clear existing preview
  preview.innerHTML = "";

  // Create preview element
  const container = document.createElement("div");
  container.className = "preview-item";
  container.style.position = "relative";
  container.style.display = "inline-block";
  container.style.margin = "5px";

  let element;
  if (url.match(/\.(jpg|jpeg|png|gif|webp)$/i)) {
    element = document.createElement("img");
    element.className = "preview-image";
    element.onclick = () => openModal(url, "image");
  } else if (url.match(/\.(mp4|avi|mov|webm)$/i)) {
    element = document.createElement("video");
    element.className = "preview-video";
    element.controls = true;
  } else {
    // Try as image first
    element = document.createElement("img");
    element.className = "preview-image";
    element.onclick = () => openModal(url, "image");
  }

  element.src = url;
  element.onerror = () => {
    showNotification(
      "Failed to load URL. Please check the URL and try again.",
      "error"
    );
    preview.innerHTML = "";
  };
  element.onload = () => {
    showNotification("URL loaded successfully", "success");
  };

  container.appendChild(element);
  preview.appendChild(container);
}
