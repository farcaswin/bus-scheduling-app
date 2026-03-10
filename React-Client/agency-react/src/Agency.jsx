import { useState, useEffect } from 'react';
import axios from 'axios';

const BASE_URL = 'http://localhost:8080';

function Agency() {
    const [isLoggedIn, setIsLoggedIn] = useState(false);
    const [user, setUser] = useState(null);
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [loginError, setLoginError] = useState('');
    const [trips, setTrips] = useState([]);
    const [error, setError] = useState('');
    const [selectedTrip, setSelectedTrip] = useState(null);
    const [reservationForm, setReservationForm] = useState({
        clientName: '',
        numSeats: 1,
    });
    const [formError, setFormError] = useState('');
    const [formSuccess, setFormSuccess] = useState('');
    const [seats, setSeats] = useState([]);
    const [searchParams, setSearchParams] = useState({
        destination: '',
        date: '',
        time: '',
    });
    const [searchError, setSearchError] = useState('');

    // Login
    const handleLogin = async () => {
        try {
            const response = await axios.post(`${BASE_URL}/agency/officepers/login`, {
                username,
                password,
            });
            setUser(response.data);
            setIsLoggedIn(true);
            setLoginError('');
            setUsername('');
            setPassword('');
        } catch (err) {
            setLoginError('Login failed. Check your credentials.');
        }
    };

    // Display trips on login
    useEffect(() => {
        if (isLoggedIn) {
            const fetchTrips = async () => {
                try {
                    const response = await axios.get(`${BASE_URL}/agency/trips`);
                    setTrips(response.data);
                    setError('');
                } catch (err) {
                    setError('Failed to fetch trips. Please ensure the backend is running.');
                }
            };
            fetchTrips();
        }
    }, [isLoggedIn]);

    // Seats displayed when trip selected
    const updateSeats = async (trip) => {
        try {
            const response = await axios.get(`${BASE_URL}/agency/reservations/trip/${trip.id}`);
            const reservations = response.data;
            const newSeats = [];
            let currentSeat = 1;
            reservations.forEach((reservation) => {
                for (let i = 0; i < reservation.numSeats; i++) {
                    newSeats.push({ seatNumber: currentSeat++, clientName: reservation.numeClient });
                }
            });
            while (currentSeat <= 18) {
                newSeats.push({ seatNumber: currentSeat++, clientName: '-' });
            }
            setSeats(newSeats);
        } catch (err) {
            setError('Failed to fetch reservations.');
        }
    };

    // Update seats when selectedTrip changes
    useEffect(() => {
        if (selectedTrip && isLoggedIn) {
            updateSeats(selectedTrip);
        } else {
            setSeats([]);
        }
    }, [selectedTrip, isLoggedIn]);

    // Handle trip selection
    const handleSelectTrip = (trip) => {
        if (isLoggedIn) {
            setSelectedTrip(trip);
            setFormError('');
            setFormSuccess('');
        }
    };

    // Reservation change
    const handleFormChange = (e) => {
        const { name, value } = e.target;
        setReservationForm((prev) => ({ ...prev, [name]: value }));
    };

    // Search change
    const handleSearchChange = (e) => {
        const { name, value } = e.target;
        setSearchParams((prev) => ({ ...prev, [name]: value }));
    };

    // Trip search
    const handleSearch = async () => {
        const { destination, date, time } = searchParams;
        if (!destination.trim() || !date.trim() || !time.trim()) {
            setSearchError('Please fill in all search fields.');
            return;
        }
        try {
            const response = await axios.get(`${BASE_URL}/agency/trips/search`, {
                params: { destination, date, time },
            });
            const trip = response.data;
            if (trip) {
                setSelectedTrip(trip);
                updateSeats(trip);
                setSearchError('');
                window.scrollTo({ top: 0, behavior: 'smooth' });
            } else {
                setTrips([]);
                setSelectedTrip(null);
                setSeats([]);
                setSearchError('No trip found.');
            }
        } catch (err) {
            setSearchError('Error searching trips.');
        }
    };

    // Add reservation
    const handleAddReservation = async () => {
        if (!isLoggedIn) {
            setFormError('Please log in to add a reservation.');
            return;
        }
        if (!selectedTrip) {
            setFormError('Please select a trip to add a reservation.');
            setFormSuccess('');
            return;
        }
        if (!reservationForm.clientName.trim()) {
            setFormError('Client name is required.');
            setFormSuccess('');
            return;
        }
        if (reservationForm.numSeats < 1 || reservationForm.numSeats > (selectedTrip.availableSeats || 0)) {
            setFormError(
                `Number of seats must be between 1 and ${selectedTrip.availableSeats} (available seats).`
            );
            setFormSuccess('');
            return;
        }

        try {
            await axios.post(`${BASE_URL}/agency/reservations`, {
                tripId: selectedTrip.id,
                numeClient: reservationForm.clientName,
                numSeats: parseInt(reservationForm.numSeats),
            });
            const response = await axios.get(`${BASE_URL}/agency/trips`);
            setTrips(response.data);
            setSelectedTrip(null);
            setReservationForm({ clientName: '', numSeats: 1 });
            setFormSuccess('Reservation added successfully!');
            setFormError('');
        } catch (err) {
            setFormError('Failed to add reservation. Please try again.');
            setFormSuccess('');
        }
    };

    // Handle logout
    const handleLogout = async () => {
        try {
            await axios.post(`${BASE_URL}/agency/officepers/logout`, {}, {
                headers: { Authorization: `Bearer ${user?.token}` }, // Adjust based on your auth mechanism
            });
            setIsLoggedIn(false);
            setUser(null);
            setTrips([]);
            setSelectedTrip(null);
            setSeats([]);
            setError('');
        } catch (err) {
            setError('Failed to logout.');
        }
    };

    if (!isLoggedIn) {
        return (
            <div className="min-h-screen bg-gray-50 flex justify-center items-center p-6">
                <div className="w-full max-w-md">
                    <h1 className="text-2xl font-semibold text-gray-900 mb-6 text-center">Login</h1>
                    {loginError && (
                        <div className="mb-4 p-3 bg-red-50 text-red-700 border border-red-200 rounded-md">
                            {loginError}
                        </div>
                    )}
                    <div className="bg-white rounded-md shadow-sm border border-gray-200 p-6">
                        <div className="mb-4">
                            <label className="block text-sm font-medium text-gray-700 mb-1">Username</label>
                            <input
                                type="text"
                                value={username}
                                onChange={(e) => setUsername(e.target.value)}
                                className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                                placeholder="Enter username"
                            />
                        </div>
                        <div className="mb-4">
                            <label className="block text-sm font-medium text-gray-700 mb-1">Password</label>
                            <input
                                type="password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                                placeholder="Enter password"
                            />
                        </div>
                        <button
                            onClick={handleLogin}
                            className="w-full p-2 rounded-md text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                        >
                            Login
                        </button>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gray-50 flex justify-center items-start p-6">
            <div className="w-full max-w-6xl">
                {/* Header */}
                <div className="flex justify-between items-center mb-6">
                    <h1 className="text-2xl font-semibold text-gray-900">Farcas' Travel Agency</h1>
                    <button
                        onClick={handleLogout}
                        className="p-2 rounded-md text-white bg-red-600 hover:bg-red-700 transition-colors duration-200"
                    >
                        Logout
                    </button>
                </div>

                {/* Error Message */}
                {error && (
                    <div className="mb-6 p-3 bg-red-50 text-red-700 border border-red-200 rounded-md">
                        {error}
                    </div>
                )}

                {/* Tables Container */}
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
                    {/* Trips Table */}
                    <div className="bg-white rounded-md shadow-sm border border-gray-200">
                        <div className="p-4 border-b border-gray-200">
                            <h2 className="text-lg font-medium text-gray-700">Available Trips</h2>
                        </div>
                        <table className="w-full border-collapse">
                            <thead>
                            <tr className="bg-gray-100 text-gray-600 text-sm font-medium uppercase">
                                <th className="p-3 text-left">ID</th>
                                <th className="p-3 text-left">Destination</th>
                                <th className="p-3 text-left">Available Seats</th>
                                <th className="p-3 text-left">Start Date</th>
                                <th className="p-3 text-left">Start Time</th>
                            </tr>
                            </thead>
                            <tbody>
                            {trips.length > 0 ? (
                                trips.map((trip) => (
                                    <tr
                                        key={trip.id}
                                        onClick={() => handleSelectTrip(trip)}
                                        className={`cursor-pointer transition-colors duration-200 ${
                                            selectedTrip && selectedTrip.id === trip.id ? 'bg-blue-50' : 'hover:bg-gray-50'
                                        }`}
                                    >
                                        <td className="p-3 text-sm text-gray-900">{trip.id}</td>
                                        <td className="p-3 text-sm text-gray-900">{trip.destination}</td>
                                        <td className="p-3 text-sm text-gray-900">{trip.availableSeats}</td>
                                        <td className="p-3 text-sm text-gray-900">{trip.startDate}</td>
                                        <td className="p-3 text-sm text-gray-900">{trip.startTime}</td>
                                    </tr>
                                ))
                            ) : (
                                <tr>
                                    <td colSpan="5" className="p-3 text-center text-sm text-gray-500">
                                        No trips available.
                                    </td>
                                </tr>
                            )}
                            </tbody>
                        </table>
                    </div>

                    {/* Seats Table */}
                    <div className="bg-white rounded-md shadow-sm border border-gray-200">
                        <div className="p-4 border-b border-gray-200">
                            <h2 className="text-lg font-medium text-gray-700">
                                Seats for {selectedTrip ? selectedTrip.destination : 'Selected Trip'}
                            </h2>
                        </div>
                        <table className="w-full border-collapse">
                            <thead>
                            <tr className="bg-gray-100 text-gray-600 text-sm font-medium uppercase">
                                <th className="p-3 text-left">Seat #</th>
                                <th className="p-3 text-left">Client Name</th>
                            </tr>
                            </thead>
                            <tbody>
                            {seats.length > 0 ? (
                                seats.map((seat, index) => (
                                    <tr key={index} className="hover:bg-gray-50">
                                        <td className="p-3 text-sm text-gray-900">{seat.seatNumber}</td>
                                        <td className="p-3 text-sm text-gray-900">{seat.clientName}</td>
                                    </tr>
                                ))
                            ) : (
                                <tr>
                                    <td colSpan="2" className="p-3 text-center text-sm text-gray-500">
                                        No seats to display. Select a trip.
                                    </td>
                                </tr>
                            )}
                            </tbody>
                        </table>
                    </div>
                </div>

                {/* Reservation Form and Search */}
                <div className="bg-white rounded-md shadow-sm border border-gray-200 p-6">
                    <h2 className="text-lg font-medium text-gray-700 mb-4">
                        Add Reservation {selectedTrip && `for Trip to ${selectedTrip.destination}`}
                    </h2>
                    {selectedTrip ? (
                        <div className="mb-4 text-sm text-gray-600">
                            Trip Details: {selectedTrip.startDate} at {selectedTrip.startTime} - Available Seats: {selectedTrip.availableSeats}
                        </div>
                    ) : (
                        <div className="mb-4 text-sm text-gray-500">
                            Please select a trip to add a reservation.
                        </div>
                    )}
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Client Name</label>
                            <input
                                type="text"
                                name="clientName"
                                value={reservationForm.clientName}
                                onChange={handleFormChange}
                                className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                                placeholder="Enter client name"
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">Number of Seats</label>
                            <input
                                type="number"
                                name="numSeats"
                                value={reservationForm.numSeats}
                                onChange={handleFormChange}
                                min="1"
                                max={selectedTrip?.availableSeats || 1}
                                className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                            />
                        </div>
                        <div className="flex items-end">
                            <button
                                onClick={handleAddReservation}
                                disabled={!selectedTrip}
                                className={`w-full p-2 rounded-md text-white font-medium transition-colors duration-200 ${
                                    selectedTrip ? 'bg-blue-600 hover:bg-blue-700' : 'bg-gray-300 cursor-not-allowed'
                                }`}
                            >
                                Add Reservation
                            </button>
                        </div>
                    </div>

                    {/* Search Div */}
                    <div className="mt-6 p-4 bg-gray-50 border border-gray-200 rounded-md">
                        <h3 className="text-md font-medium text-gray-700 mb-2">Search Trip</h3>
                        {searchError && (
                            <div className="mb-2 p-2 bg-red-50 text-red-700 border border-red-200 rounded-md">
                                {searchError}
                            </div>
                        )}
                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">Destination</label>
                                <input
                                    type="text"
                                    name="destination"
                                    value={searchParams.destination}
                                    onChange={handleSearchChange}
                                    className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                                    placeholder="Enter destination"
                                />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">Date</label>
                                <input
                                    type="text"
                                    name="date"
                                    value={searchParams.date}
                                    onChange={handleSearchChange}
                                    className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                                    placeholder="YYYY-MM-DD"
                                />
                            </div>
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">Time</label>
                                <input
                                    type="text"
                                    name="time"
                                    value={searchParams.time}
                                    onChange={handleSearchChange}
                                    className="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent"
                                    placeholder="HH:MM"
                                />
                            </div>
                        </div>
                        <button
                            onClick={handleSearch}
                            className="mt-4 w-full md:w-auto p-2 rounded-md text-white bg-blue-600 hover:bg-blue-700 transition-colors duration-200"
                        >
                            Search
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default Agency;