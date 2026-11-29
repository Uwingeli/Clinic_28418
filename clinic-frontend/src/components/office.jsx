import { useState, useEffect } from 'react';
import axios from 'axios';

function Office() {
    const [officeNumber, setOfficeNumber] = useState('');
    const [officeName, setOfficeName] = useState('');
    const [offices, setOffices] = useState([]);
    const [search, setSearch] = useState('');

    const saveOffice = async (e) => {
        e.preventDefault();

        const office = {
            officeNumber: Number(officeNumber),
            name: officeName,
        };

        try {
            const response = await axios.post('http://localhost:8080/api/offices/save', office);
            //console.log(response);
            alert(response.data);

            setOfficeNumber('');
            setOfficeName('');

            await getAllOffices(); 
        }
        catch (error) {
            alert(error.response?.data || error.message);
        }
        console.log(office);
    };

    const getAllOffices = async () => {
        try {
            const response = await axios.get('http://localhost:8080/api/offices/find/all');
            //console.log(response.data);
            setOffices(response.data);
        }
        catch (error) {
            console.log(error);
        }
    };
        useEffect(() => {
            getAllOffices();
        }, []);
    const filteredOffices = offices.filter((office) =>
        String(office.officeNumber).includes(search) || String(office.name || '').toLowerCase().includes(search.toLowerCase())
    );
    const deleteOffice = async (officeNumber) => {
        try {
            const response = await axios.delete(`http://localhost:8080/api/offices/delete/${officeNumber}`);
            alert(response.data);
            await getAllOffices();

        }
        catch (error) {
            alert(error.response?.data || error.message);
        }
        
    };

    return (
        <div>
            <h2>REGISTER OFFICE</h2>

            <form onSubmit={saveOffice}>
                <label htmlFor="officeNumber">Office Number:</label>
                <input
                    id="officeNumber"
                    type="number"
                    value={officeNumber}
                    onChange={(e) => setOfficeNumber(e.target.value)}
                    required
                />
                <br /><br />

                <label htmlFor="officeName">Office Name:</label>
                <input
                    id="officeName"
                    type="text"
                    value={officeName}
                    onChange={(e) => setOfficeName(e.target.value)}
                />
                <br /><br />

                <button type="submit">SAVE</button>
            </form>
            <br /><br />

            <h2>SEARCH OFFICE</h2>
            <input
                type="text"
                placeholder="Search by office number or name"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                style={{ width: '300px', padding: '5px' }}
            />
            <button style={{ padding: '5px 10px' }} onClick={() => setSearch('')}>Clear</button>
            <br /><br />
            <h1>All Offices</h1>
            <table border= "1" style={{ borderCollapse: 'collapse', width: '100%' }}>
                <thead>
                    <tr>
                        <th style={{ width: '200px'}}>ID</th>
                        <th>Office Number</th>
                        <th>Office Name</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    {filteredOffices.map((office) => (
                        <tr key={office.id}>
                            <td>{office.id}</td>
                            <td>{office.officeNumber}</td>
                            <td>{office.name}</td>
                            <td>
                                <button onClick={() => deleteOffice(office.officeNumber)}>Delete</button>
                            </td>

                        </tr>
                        
                    ))}
                </tbody>
            </table>
        </div>
    );
}

export default Office;