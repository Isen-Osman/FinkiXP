import React from 'react';
import useLeaderboard from "../../../hooks/useLeaderboard.js";
import Leaderboard from "../../components/Leaderboard/Leaderboard.jsx";

const LeaderboardPage = () => {
    const {users, loading} = useLeaderboard();

    return (
        <div className={"mx-auto"}>
            <Leaderboard
                users={users}
                loading={loading}
            />
        </div>
    );
};

export default LeaderboardPage;
