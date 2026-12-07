import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router';
import TaskQuiz from './TaskQuiz.jsx';
import taskRepository from '../../../../repository/taskRepository.js';

vi.mock('../../../../repository/taskRepository.js', () => ({
    default: {
        findById: vi.fn(),
        getQuiz: vi.fn(),
        submitQuiz: vi.fn(),
    },
}));

const mockedRepository = vi.mocked(taskRepository);

const task = {id: 5, name: 'Тест задача', xp: 40};

const questions = [
    {
        id: 1,
        text: 'Прашање 1',
        options: [
            {id: 10, text: 'Одговор А'},
            {id: 11, text: 'Одговор Б'},
        ],
    },
    {
        id: 2,
        text: 'Прашање 2',
        options: [
            {id: 20, text: 'Одговор В'},
            {id: 21, text: 'Одговор Г'},
        ],
    },
];

const renderQuiz = () => render(
    <MemoryRouter initialEntries={['/tasks/5/quiz']}>
        <Routes>
            <Route path="/tasks/:id/quiz" element={<TaskQuiz/>}/>
        </Routes>
    </MemoryRouter>
);

const answerEverything = async (user) => {
    await user.click(screen.getByRole('radio', {name: 'Одговор А'}));
    await user.click(screen.getByRole('radio', {name: 'Одговор Г'}));
};

beforeEach(() => {
    vi.clearAllMocks();
    mockedRepository.findById.mockResolvedValue({data: task});
    mockedRepository.getQuiz.mockResolvedValue({data: questions});
});

describe('TaskQuiz', () => {
    it('loads and renders all questions and options', async () => {
        renderQuiz();

        expect(await screen.findByText(/Прашање 1/)).toBeInTheDocument();
        expect(screen.getByText(/Прашање 2/)).toBeInTheDocument();
        expect(screen.getByRole('radio', {name: 'Одговор А'})).toBeInTheDocument();
        expect(screen.getByRole('radio', {name: 'Одговор Г'})).toBeInTheDocument();
        expect(mockedRepository.getQuiz).toHaveBeenCalledWith('5');
    });

    it('keeps submit disabled until every question is answered', async () => {
        const user = userEvent.setup();
        renderQuiz();
        await screen.findByText(/Прашање 1/);

        const submit = screen.getByRole('button', {name: /Заврши/});
        expect(submit).toBeDisabled();

        await user.click(screen.getByRole('radio', {name: 'Одговор А'}));
        expect(submit).toBeDisabled();

        await user.click(screen.getByRole('radio', {name: 'Одговор Г'}));
        expect(submit).toBeEnabled();
    });

    it('submits the selected answers and renders the result', async () => {
        const user = userEvent.setup();
        mockedRepository.submitQuiz.mockResolvedValue({
            data: {
                scorePercent: 100,
                correctAnswers: 2,
                totalQuestions: 2,
                xpAwarded: 40,
                leveledUp: true,
                level: 2,
                xpPoints: 20,
                results: [
                    {
                        questionId: 1,
                        questionText: 'Прашање 1',
                        correct: true,
                        chosenOptionId: 10,
                        chosenOptionText: 'Одговор А',
                        correctOptionId: 10,
                        correctOptionText: 'Одговор А',
                        explanation: null,
                    },
                    {
                        questionId: 2,
                        questionText: 'Прашање 2',
                        correct: true,
                        chosenOptionId: 21,
                        chosenOptionText: 'Одговор Г',
                        correctOptionId: 21,
                        correctOptionText: 'Одговор Г',
                        explanation: null,
                    },
                ],
            },
        });

        renderQuiz();
        await screen.findByText(/Прашање 1/);
        await answerEverything(user);
        await user.click(screen.getByRole('button', {name: /Заврши/}));

        expect(await screen.findByText('Резултат')).toBeInTheDocument();
        expect(screen.getByText('100%')).toBeInTheDocument();
        expect(mockedRepository.submitQuiz).toHaveBeenCalledWith('5', [
            {questionId: 1, optionId: 10},
            {questionId: 2, optionId: 21},
        ]);
    });

    it('shows a friendly error when the task is already completed', async () => {
        const user = userEvent.setup();
        mockedRepository.submitQuiz.mockRejectedValue({response: {status: 409}});

        renderQuiz();
        await screen.findByText(/Прашање 1/);
        await answerEverything(user);
        await user.click(screen.getByRole('button', {name: /Заврши/}));

        expect(await screen.findByText('Оваа задача е веќе завршена.')).toBeInTheDocument();
    });

    it('shows an empty state when the task has no quiz', async () => {
        mockedRepository.getQuiz.mockResolvedValue({data: []});

        renderQuiz();

        expect(await screen.findByText(/нема квиз/)).toBeInTheDocument();
    });
});
