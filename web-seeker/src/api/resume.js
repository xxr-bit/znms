import request from './request'

export function listResumes() {
  return request.get('/resumes')
}

export function uploadResume(file, { title, onProgress } = {}) {
  const form = new FormData()
  form.append('file', file)
  if (title) form.append('title', title)

  return request.post('/resumes/upload', form, {
    timeout: 120000,
    onUploadProgress: (event) => {
      if (event.total && onProgress) {
        onProgress(Math.round((event.loaded * 100) / event.total))
      }
    },
  })
}

export function getResume(id) {
  return request.get(`/resumes/${id}`)
}

export function updateResume(id, payload) {
  return request.put(`/resumes/${id}`, payload)
}

export function deleteResume(id) {
  return request.delete(`/resumes/${id}`)
}

export function setDefaultResume(id) {
  return request.put(`/resumes/${id}/default`)
}

export function getResumeStatus(id) {
  return request.get(`/resumes/${id}/status`)
}

export function retryParse(id) {
  return request.post(`/resumes/${id}/retry-parse`)
}