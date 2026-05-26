import { Navbar, Nav, Container, Button } from 'react-bootstrap';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { isAuthenticated, isAdmin, logout } from '../auth';

const NavigationBar = () => {
    const location = useLocation();
    const navigate = useNavigate();
    const auth = isAuthenticated();
    const admin = isAdmin();

    const isActive = (path: string) => location.pathname === path ? 'active' : '';

    return (
        <Navbar bg="dark" variant="dark" expand="lg" sticky="top">
            <Container>
                <Navbar.Brand as={Link} to="/">RAF News</Navbar.Brand>
                <Navbar.Toggle aria-controls="main-nav" />
                <Navbar.Collapse id="main-nav">
                    <Nav className="me-auto">
                        <Nav.Link as={Link} to="/" className={isActive('/')}>
                            Pocetna
                        </Nav.Link>
                        <Nav.Link as={Link} to="/news" className={isActive('/news')}>
                            Vesti
                        </Nav.Link>
                        {auth && (
                            <Nav.Link as={Link} to="/cms" className={isActive('/cms')}>
                                CMS
                            </Nav.Link>
                        )}
                        {admin && (
                            <Nav.Link as={Link} to="/cms/users" className={isActive('/cms/users')}>
                                Korisnici
                            </Nav.Link>
                        )}
                    </Nav>
                    <Nav>
                        {auth ? (
                            <Button
                                variant="outline-danger"
                                onClick={() => logout(navigate)}
                            >
                                Odjavi se
                            </Button>
                        ) : (
                            <Button
                                variant="outline-success"
                                onClick={() => navigate('/login')}
                            >
                                Prijavi se
                            </Button>
                        )}
                    </Nav>
                </Navbar.Collapse>
            </Container>
        </Navbar>
    );
};

export default NavigationBar;