import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router';
import SubjectDetails from './SubjectDetails.jsx';
import useSubjectDetails from '../../../../hooks/useSubjectDetails.js';

vi.mock('../../../../hooks/useSubjectDetails.js', () => ({
    default: vi.fn(),
}));

const mockedSubjectDetails = vi.mocked(useSubjectDetails);

const tasks = [
    {id: 1, name: 'Задача 1', description: 'Опис 1', xp: 40, completed: true, difficulty: 'EASY'},
    {id: 2, name: 'Задача 2', description: 'Опис 2', xp: 60, completed: false, difficulty: 'HARD'},
];

const renderSubject = () => render(
    <MemoryRouter initialEntries={['/subject/1']}>
        <Routes>
            <Route path="/subject/:id" element={<SubjectDetails/>}/>
            <Route path="/tasks/:id" element={<div>Страница за задача</div>}/>
        </Routes>
    </MemoryRouter>
);

beforeEach(() => {
    vi.clearAllMocks();
    mockedSubjectDetails.mockReturnValue({
        subject: {id: 1, name: 'ООП'},
        tasks,
        loading: false,
    });
});

describe('SubjectDetails', () => {
    it('renders the subject name and its tasks', () => {
        renderSubject();

        expect(screen.getByRole('heading', {name: 'ООП'})).toBeInTheDocument();
        expect(screen.getByText('Задача 1')).toBeInTheDocument();
        expect(screen.getByText('Задача 2')).toBeInTheDocument();
    });

    it('computes total xp, completed count and task count', () => {
        renderSubject();

        expect(screen.getByText('Вкупно XP').parentElement).toHaveTextContent('100');
        expect(screen.getByText('Завршени задачи').parentElement).toHaveTextContent('1');
        expect(screen.getByText('Вкупно задачи').parentElement).toHaveTextContent('2');
    });

    it('navigates to task details when a task is clicked', async () => {
        const user = userEvent.setup();
        renderSubject();

        await user.click(screen.getByText('Задача 1'));

        expect(await screen.findByText('Страница за задача')).toBeInTheDocument();
    });

    it('shows a spinner while loading', () => {
        mockedSubjectDetails.mockReturnValue({subject: null, tasks: [], loading: true});
        const {container} = renderSubject();

        expect(container.querySelector('.animate-spin')).not.toBeNull();
    });
});
