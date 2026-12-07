import React, {useEffect, useState} from 'react';
import {BiExit} from "react-icons/bi";
import {FaPlus, FaTrash} from "react-icons/fa";
import taskRepository from "../../../../repository/taskRepository.js";
import '../AddTaskDialog/AddTaskDialog.css';

const emptyQuestion = () => ({
    text: '',
    explanation: '',
    options: [
        {text: '', correct: true},
        {text: '', correct: false},
    ],
});

const QuizDialog = ({open, task, onClose}) => {
    const [questions, setQuestions] = useState([]);
    const [loading, setLoading] = useState(false);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState(null);

    useEffect(() => {
        if (!open || !task?.id) return;
        setLoading(true);
        setError(null);
        taskRepository.getQuizForAdmin(task.id)
            .then((response) => {
                const mapped = (response.data ?? []).map((question) => ({
                    text: question.text,
                    explanation: question.explanation ?? '',
                    options: question.options.map((option) => ({
                        text: option.text,
                        correct: option.correct,
                    })),
                }));
                setQuestions(mapped);
            })
            .catch(() => setError('Не можат да се вчитаат прашањата.'))
            .finally(() => setLoading(false));
    }, [open, task?.id]);

    const updateQuestion = (index, changes) => {
        setQuestions((previous) =>
            previous.map((question, i) => (i === index ? {...question, ...changes} : question))
        );
    };

    const updateOption = (questionIndex, optionIndex, changes) => {
        setQuestions((previous) =>
            previous.map((question, i) => {
                if (i !== questionIndex) return question;
                return {
                    ...question,
                    options: question.options.map((option, j) =>
                        j === optionIndex ? {...option, ...changes} : option
                    ),
                };
            })
        );
    };

    const addQuestion = () => setQuestions((previous) => [...previous, emptyQuestion()]);

    const removeQuestion = (index) =>
        setQuestions((previous) => previous.filter((_, i) => i !== index));

    const addOption = (questionIndex) => {
        setQuestions((previous) =>
            previous.map((question, i) =>
                i === questionIndex
                    ? {...question, options: [...question.options, {text: '', correct: false}]}
                    : question
            )
        );
    };

    const removeOption = (questionIndex, optionIndex) => {
        setQuestions((previous) =>
            previous.map((question, i) => {
                if (i !== questionIndex) return question;
                return {
                    ...question,
                    options: question.options.filter((_, j) => j !== optionIndex),
                };
            })
        );
    };

    const setCorrect = (questionIndex, optionIndex) => {
        setQuestions((previous) =>
            previous.map((question, i) => {
                if (i !== questionIndex) return question;
                return {
                    ...question,
                    options: question.options.map((option, j) => ({
                        ...option,
                        correct: j === optionIndex,
                    })),
                };
            })
        );
    };

    const validate = () => {
        if (questions.length === 0) return 'Додај барем едно прашање.';
        for (const [index, question] of questions.entries()) {
            if (!question.text.trim()) return `Прашање ${index + 1}: текстот е задолжителен.`;
            if (question.options.length < 2) return `Прашање ${index + 1}: потребни се барем две опции.`;
            if (question.options.some((option) => !option.text.trim())) {
                return `Прашање ${index + 1}: сите опции мора да имаат текст.`;
            }
            if (question.options.filter((option) => option.correct).length !== 1) {
                return `Прашање ${index + 1}: точно еден одговор мора да биде означен како точен.`;
            }
        }
        return null;
    };

    const handleSave = () => {
        const validationError = validate();
        if (validationError) {
            setError(validationError);
            return;
        }
        setError(null);
        setSaving(true);
        taskRepository.saveQuiz(task.id, questions)
            .then(() => onClose())
            .catch(() => setError('Зачувувањето не успеа. Обиди се повторно.'))
            .finally(() => setSaving(false));
    };

    if (!open) return null;

    return (
        <div className="dialog-overlay" onClick={onClose}>
            <div
                className="dialog-content"
                style={{maxWidth: '720px'}}
                onClick={(event) => event.stopPropagation()}
            >
                <div className="flex items-center justify-between px-6 pt-5">
                    <h2 className="text-xl font-bold text-gray-900">
                        Квиз — {task?.name}
                    </h2>
                    <button className="dialog-close-btn" onClick={onClose} aria-label="Close dialog">
                        <BiExit className="size-8 text-black hover:scale-105"/>
                    </button>
                </div>

                <div className="px-6 pb-6 pt-4">
                    {loading ? (
                        <div className="flex justify-center py-10">
                            <div className="animate-spin rounded-full h-10 w-10 border-b-4 border-blue-600"/>
                        </div>
                    ) : (
                        <div className="space-y-4">
                            {questions.length === 0 && (
                                <p className="text-gray-500 text-sm">
                                    Сè уште нема прашања. Додај прво прашање.
                                </p>
                            )}

                            {questions.map((question, questionIndex) => (
                                <div key={questionIndex} className="rounded-2xl border border-gray-200 p-4 bg-gray-50">
                                    <div className="flex items-start gap-2">
                                        <textarea
                                            className="form-textarea"
                                            placeholder={`Прашање ${questionIndex + 1}`}
                                            value={question.text}
                                            onChange={(event) => updateQuestion(questionIndex, {text: event.target.value})}
                                        />
                                        <button
                                            type="button"
                                            onClick={() => removeQuestion(questionIndex)}
                                            className="text-red-500 hover:text-red-700 p-2"
                                            aria-label="Remove question"
                                        >
                                            <FaTrash/>
                                        </button>
                                    </div>

                                    <div className="mt-3 space-y-2">
                                        {question.options.map((option, optionIndex) => (
                                            <div key={optionIndex} className="flex items-center gap-2">
                                                <input
                                                    type="radio"
                                                    name={`correct-${questionIndex}`}
                                                    checked={option.correct}
                                                    onChange={() => setCorrect(questionIndex, optionIndex)}
                                                    className="accent-green-600"
                                                    title="Точен одговор"
                                                />
                                                <input
                                                    type="text"
                                                    className="form-input"
                                                    placeholder={`Опција ${optionIndex + 1}`}
                                                    value={option.text}
                                                    onChange={(event) =>
                                                        updateOption(questionIndex, optionIndex, {text: event.target.value})
                                                    }
                                                />
                                                <button
                                                    type="button"
                                                    onClick={() => removeOption(questionIndex, optionIndex)}
                                                    className="text-red-400 hover:text-red-600 p-2"
                                                    aria-label="Remove option"
                                                >
                                                    <FaTrash size={12}/>
                                                </button>
                                            </div>
                                        ))}
                                        <button
                                            type="button"
                                            onClick={() => addOption(questionIndex)}
                                            className="text-sm text-blue-600 hover:text-blue-800 font-medium"
                                        >
                                            + Додај опција
                                        </button>
                                    </div>

                                    <input
                                        type="text"
                                        className="form-input mt-3"
                                        placeholder="Објаснување (опционално)"
                                        value={question.explanation}
                                        onChange={(event) =>
                                            updateQuestion(questionIndex, {explanation: event.target.value})
                                        }
                                    />
                                </div>
                            ))}

                            <button
                                type="button"
                                onClick={addQuestion}
                                className="flex items-center gap-2 text-blue-600 hover:text-blue-800 font-semibold"
                            >
                                <FaPlus/> Додај прашање
                            </button>
                        </div>
                    )}

                    {error && (
                        <div className="mt-4 rounded-xl bg-red-50 border border-red-200 text-red-700 p-3 text-sm">
                            {error}
                        </div>
                    )}

                    <div className="dialog-actions">
                        <button
                            type="button"
                            onClick={onClose}
                            className="btn bg-white hover:bg-gray-200 hover:scale-105"
                        >
                            Откажи
                        </button>
                        <button
                            type="button"
                            onClick={handleSave}
                            disabled={saving || loading}
                            className={`btn text-white font-bold py-2 px-4 rounded-full flex justify-center ${saving || loading ? 'bg-gray-400 cursor-not-allowed' : 'bg-blue-500 hover:bg-blue-600 hover:scale-105'}`}
                        >
                            {saving ? 'Се зачувува...' : 'Зачувај квиз'}
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default QuizDialog;
