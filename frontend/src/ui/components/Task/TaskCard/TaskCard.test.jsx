import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter, Route, Routes } from 'react-router';
import TaskCard from './TaskCard.jsx';
import useUserDetails from '../../../../hooks/useUserDetails.js';

vi.mock('../../../../hooks/useUserDetails.js', () => ({
    default: vi.fn(),
}));

const mockedUserDetails = vi.mocked(useUserDetails);

const task = {
    id: 7,
    name: 'Наследување во Java',
    description: 'Пример за наследување',
    subject: 'ООП',
    xp: 40,
    difficulty: 'MEDIUM',
};

const renderCard = () => render(
    <MemoryRouter initialEntries={['/']}>
        <Routes>
            <Route
                path="/"
                element={<TaskCard task={task} subjects={[]} onUpdate={vi.fn()} onDelete={vi.fn()}/>}
            />
            <Route path="/tasks/:id" element={<div>Страница за задача</div>}/>
        </Routes>
    </MemoryRouter>
);

beforeEach(() => {
    vi.clearAllMocks();
    mockedUserDetails.mockReturnValue({role: 'ROLE_USER'});
});

describe('TaskCard', () => {
    it('renders the task basics', () => {
        renderCard();

        expect(screen.getByRole('heading', {name: task.name})).toBeInTheDocument();
        expect(screen.getByText('ООП')).toBeInTheDocument();
        expect(screen.getByText('40 XP')).toBeInTheDocument();
        expect(screen.getByText('MEDIUM')).toBeInTheDocument();
    });

    it('navigates to the task details when clicked', async () => {
        const user = userEvent.setup();
        renderCard();

        await user.click(screen.getByRole('heading', {name: task.name}));

        expect(await screen.findByText('Страница за задача')).toBeInTheDocument();
    });

    it('hides admin controls from regular users', () => {
        renderCard();

        expect(screen.queryByLabelText('Quiz')).not.toBeInTheDocument();
        expect(screen.queryByLabelText('Edit')).not.toBeInTheDocument();
        expect(screen.queryByLabelText('Delete')).not.toBeInTheDocument();
    });

    it('shows admin controls for admins', () => {
        mockedUserDetails.mockReturnValue({role: 'ROLE_ADMIN'});
        renderCard();

        expect(screen.getByLabelText('Quiz')).toBeInTheDocument();
        expect(screen.getByLabelText('Edit')).toBeInTheDocument();
        expect(screen.getByLabelText('Delete')).toBeInTheDocument();
    });
});
