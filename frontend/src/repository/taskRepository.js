import axiosInstance from "../axios /axios.js";

const taskRepository = {
    findAll: async () => {
        return await axiosInstance.get('/tasks')
    },
    findById: async (id) => {
        return await axiosInstance.get(`/tasks/${id}`)
    },
    create: async (data) => {
        return await axiosInstance.post('/tasks/add', data)
    },
    edit: async (id, data) => {
        return await axiosInstance.put(`/tasks/edit/${id}`, data)
    },
    delete: async (id) => {
        return await axiosInstance.delete(`/tasks/delete/${id}`)
    },
    complete: async (id) => {
        return await axiosInstance.post(`/tasks/${id}/complete`)
    },
    findByDifficulty: async (difficulty) => {
        return await axiosInstance.get(`/tasks/by-difficulty?difficulty=${difficulty}`);
    },
    sort: async (sortOrder) => {
        return await axiosInstance.get(`/tasks/sorted?sort=${sortOrder}`);
    },
    getQuiz: async (id) => {
        return await axiosInstance.get(`/tasks/${id}/quiz`);
    },
    getQuizForAdmin: async (id) => {
        return await axiosInstance.get(`/tasks/${id}/quiz/manage`);
    },
    saveQuiz: async (id, questions) => {
        return await axiosInstance.put(`/tasks/${id}/quiz`, questions);
    },
    submitQuiz: async (id, answers) => {
        return await axiosInstance.post(`/tasks/${id}/quiz/submit`, {answers});
    }
};

export default taskRepository;