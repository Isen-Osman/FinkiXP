import React, {useEffect, useState} from 'react';
import useTaskDetails from "/src/hooks/useTaskDetails.js";
import {FaRegListAlt, FaCheckCircle, FaTimesCircle, FaArrowLeft} from 'react-icons/fa';
import {MdOutlineQuiz} from 'react-icons/md';
import {useParams, useNavigate} from "react-router";
import Breadcrumb from "../../Layout/Breadcrumb/Breadcrump.jsx";
import taskRepository from "../../../../repository/taskRepository.js";

const TaskQuiz = () => {
    const {id} = useParams();
    const {task, loading} = useTaskDetails(id);
    const navigate = useNavigate();

    const [questions, setQuestions] = useState([]);
    const [quizLoading, setQuizLoading] = useState(true);
    const [answers, setAnswers] = useState({});
    const [result, setResult] = useState(null);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState(null);

    useEffect(() => {
        setAnswers({});
        setResult(null);
        setError(null);
        setSubmitting(false);
        setQuestions([]);
        setQuizLoading(true);
        taskRepository.getQuiz(id)
            .then((response) => setQuestions(response.data ?? []))
            .catch(() => setQuestions([]))
            .finally(() => setQuizLoading(false));
    }, [id]);

    const breadcrumbItems = [
        { label: "Home", to: "/" },
        { label: "Tasks", to: "/tasks" },
        { label: "Task Details", to: `/tasks/${id}` },
        { label: "Quiz" }
    ];

    const handleSelect = (questionId, optionId) => {
        setAnswers((previous) => ({...previous, [questionId]: optionId}));
    };

    const allAnswered = questions.length > 0 && questions.every((question) => answers[question.id] != null);

    const handleSubmit = () => {
        setError(null);
        setSubmitting(true);
        const payload = questions.map((question) => ({
            questionId: question.id,
            optionId: answers[question.id],
        }));

        taskRepository.submitQuiz(id, payload)
            .then((response) => setResult(response.data))
            .catch((err) => {
                if (err.response?.status === 409) {
                    setError("Оваа задача е веќе завршена.");
                } else if (err.response?.status === 400) {
                    setError("Одговори на сите прашања пред да завршиш.");
                } else if (err.response?.status === 401) {
                    setError("Мора да бидеш најавен за да завршиш задача.");
                } else {
                    setError("Настана грешка при поднесување. Обиди се повторно.");
                }
            })
            .finally(() => setSubmitting(false));
    };

    if (loading || quizLoading) {
        return (
            <div className="flex justify-center items-center min-h-[40vh]">
                <div className="animate-spin rounded-full h-16 w-16 border-b-4 border-blue-600"/>
            </div>
        );
    }

    if (!task) {
        return <div className="text-center text-gray-500 py-20">Task not found.</div>;
    }

    if (result) {
        return (
            <div className={"my-5 mb-10"}>
                <div className="container mx-auto px-5">
                    <Breadcrumb items={breadcrumbItems}/>
                </div>
                <div className="flex items-center justify-center px-2">
                    <div className="w-full max-w-2xl bg-white/60 backdrop-blur-2xl rounded-3xl shadow-2xl p-8 border border-white/40">
                        <div className="text-center mb-8">
                            <h1 className="text-3xl font-extrabold text-blue-900 mb-2">Резултат</h1>
                            <div className="text-6xl font-black text-purple-600 mb-2">{result.scorePercent}%</div>
                            <p className="text-gray-700 text-lg">
                                {result.correctAnswers} / {result.totalQuestions} точни одговори
                            </p>
                            <div className="flex flex-wrap justify-center gap-3 mt-5">
                                <div className="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-purple-200 to-purple-400 rounded-full text-purple-900 font-semibold">
                                    +{result.xpAwarded} XP
                                </div>
                                <div className="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-blue-200 to-blue-400 rounded-full text-blue-900 font-semibold">
                                    Ниво {result.level}
                                </div>
                                {result.leveledUp && (
                                    <div className="flex items-center gap-2 px-4 py-2 bg-gradient-to-r from-green-200 to-green-400 rounded-full text-green-900 font-semibold">
                                        <FaCheckCircle className="text-green-600"/>
                                        Ново ниво!
                                    </div>
                                )}
                            </div>
                        </div>

                        <div className="space-y-4">
                            {result.results.map((item, index) => (
                                <div
                                    key={item.questionId}
                                    className={`rounded-2xl p-4 border ${item.correct ? 'bg-green-50/80 border-green-200' : 'bg-red-50/80 border-red-200'}`}
                                >
                                    <div className="flex items-start gap-3">
                                        {item.correct
                                            ? <FaCheckCircle className="text-green-500 text-xl mt-1 shrink-0"/>
                                            : <FaTimesCircle className="text-red-500 text-xl mt-1 shrink-0"/>}
                                        <div className="flex-1">
                                            <p className="font-semibold text-gray-900">
                                                {index + 1}. {item.questionText}
                                            </p>
                                            <p className="text-sm text-gray-700 mt-1">
                                                Твој одговор: {item.chosenOptionText ?? <span className="italic">нема одговор</span>}
                                            </p>
                                            {!item.correct && item.correctOptionText && (
                                                <p className="text-sm text-green-700 mt-1">
                                                    Точен одговор: {item.correctOptionText}
                                                </p>
                                            )}
                                            {item.explanation && (
                                                <p className="text-sm text-gray-500 mt-2 italic">{item.explanation}</p>
                                            )}
                                        </div>
                                    </div>
                                </div>
                            ))}
                        </div>

                        <button
                            onClick={() => navigate('/tasks')}
                            className="flex items-center justify-center gap-2 px-8 py-3 mt-8 bg-gradient-to-r from-blue-600 to-indigo-400 text-white rounded-full shadow-lg hover:scale-105 transition-all duration-200 text-lg font-semibold w-full"
                        >
                            <FaArrowLeft/>
                            Назад кон задачи
                        </button>
                    </div>
                </div>
            </div>
        );
    }

    if (questions.length === 0) {
        return (
            <div className={"my-5 mb-10"}>
                <div className="container mx-auto px-5">
                    <Breadcrumb items={breadcrumbItems}/>
                </div>
                <div className="flex items-center justify-center px-2">
                    <div className="w-full max-w-2xl bg-white/60 backdrop-blur-2xl rounded-3xl shadow-2xl p-8 border border-white/40 text-center">
                        <p className="text-gray-700 text-lg mb-6">
                            Оваа задача сè уште нема квиз. Побарај од администратор да додаде прашања.
                        </p>
                        <button
                            onClick={() => navigate(`/tasks/${id}`)}
                            className="inline-flex items-center justify-center gap-2 px-8 py-3 bg-gradient-to-r from-blue-600 to-indigo-400 text-white rounded-full shadow-lg hover:scale-105 transition-all duration-200 text-lg font-semibold"
                        >
                            <FaArrowLeft/>
                            Кон задача
                        </button>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className={"my-5 mb-10"}>
            <div className="container mx-auto px-5">
                <Breadcrumb items={breadcrumbItems} />
            </div>
            <div className="flex items-center justify-center px-2">
                <div className="w-full max-w-2xl bg-white/60 backdrop-blur-2xl rounded-3xl shadow-2xl p-8 animate-fade-in border border-white/40 relative overflow-hidden">
                    <div className="absolute -top-16 -right-16 w-56 h-56 bg-gradient-to-br from-purple-300 to-blue-200 opacity-30 rounded-full blur-2xl z-0"/>
                    <div className="relative z-10">
                        <div className="flex items-center gap-4 mb-8">
                            <FaRegListAlt className="text-4xl text-blue-700 drop-shadow"/>
                            <div>
                                <p className="text-sm text-gray-500 font-medium">Квиз</p>
                                <h1 className="text-3xl font-extrabold text-blue-900 drop-shadow-lg tracking-tight">
                                    {task.name}
                                </h1>
                            </div>
                        </div>

                        <div className="flex items-center gap-2 mb-4">
                            <MdOutlineQuiz className="text-2xl text-blue-600"/>
                            <span className="text-xl font-semibold text-gray-700">
                                Одговори на {questions.length} {questions.length === 1 ? 'прашање' : 'прашања'}
                            </span>
                        </div>

                        <div className="space-y-5">
                            {questions.map((question, index) => (
                                <div key={question.id} className="rounded-2xl bg-white/70 border border-blue-100 p-5">
                                    <p className="font-semibold text-gray-900 mb-3">
                                        {index + 1}. {question.text}
                                    </p>
                                    <div className="space-y-2">
                                        {question.options.map((option) => {
                                            const selected = answers[question.id] === option.id;
                                            return (
                                                <label
                                                    key={option.id}
                                                    className={`flex items-center gap-3 px-4 py-2 rounded-xl border cursor-pointer transition-all ${selected ? 'border-blue-400 bg-blue-50' : 'border-gray-200 hover:bg-gray-50'}`}
                                                >
                                                    <input
                                                        type="radio"
                                                        name={`question-${question.id}`}
                                                        value={option.id}
                                                        checked={selected}
                                                        onChange={() => handleSelect(question.id, option.id)}
                                                        className="accent-blue-600"
                                                    />
                                                    <span className="text-gray-800">{option.text}</span>
                                                </label>
                                            );
                                        })}
                                    </div>
                                </div>
                            ))}
                        </div>

                        {error && (
                            <div className="mt-5 rounded-2xl bg-red-50 border border-red-200 text-red-700 p-4">
                                {error}
                            </div>
                        )}
                    </div>

                    <button
                        onClick={handleSubmit}
                        disabled={!allAnswered || submitting}
                        className={`flex items-center justify-center gap-2 px-8 py-3 mt-6 text-white rounded-full shadow-lg transition-all duration-200 text-lg font-semibold w-full ${allAnswered && !submitting ? 'bg-gradient-to-r from-green-600 to-emerald-400 hover:scale-105 hover:from-green-700 hover:to-emerald-500' : 'bg-gray-400 cursor-not-allowed'}`}
                    >
                        <FaCheckCircle/>
                        {submitting ? 'Се поднесува...' : 'Заврши'}
                    </button>
                    {!allAnswered && (
                        <p className="text-center text-sm text-gray-500 mt-2">
                            Одговори на сите прашања за да ја завршиш задачата.
                        </p>
                    )}
                    {Object.keys(answers).length > 0 && (
                        <button
                            type="button"
                            onClick={() => setAnswers({})}
                            className="flex items-center justify-center gap-2 px-8 py-3 mt-3 text-blue-700 bg-blue-50 border border-blue-200 rounded-full shadow transition-all duration-200 hover:bg-blue-100 text-base font-semibold w-full"
                        >
                            <FaArrowLeft/>
                            Ресетирај одговори
                        </button>
                    )}
                </div>

                <style>{`
                @keyframes fade-in {
                  from { opacity: 0; transform: translateY(30px); }
                  to { opacity: 1; transform: translateY(0); }
                }
                .animate-fade-in { animation: fade-in 0.7s cubic-bezier(.4,0,.2,1) both; }
              `}</style>
            </div>
        </div>
    );
};

export default TaskQuiz;
