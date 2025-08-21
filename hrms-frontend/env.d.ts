/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_API_BASE_URL: string
  // Diğer env değişkenlerin buraya
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
