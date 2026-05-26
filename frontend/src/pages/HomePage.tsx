import { useEffect, useState } from 'react';
import { Container, Row, Col, Spinner, Alert } from 'react-bootstrap';
import { getLatestNews, getMostReadNews } from '../api/newsApi';
import type {News} from '../types';
import NewsCard from '../components/NewsCard';

const HomePage = () => {
    const [latestNews, setLatestNews]   = useState<News[]>([]);
    const [mostRead, setMostRead]       = useState<News[]>([]);
    const [loading, setLoading]         = useState(true);
    const [error, setError]             = useState('');

    useEffect(() => {
        const fetchData = async () => {
            try {
                const [latest, popular] = await Promise.all([
                    getLatestNews(),
                    getMostReadNews(),
                ]);
                setLatestNews(latest);
                setMostRead(popular);
            } catch {
                setError('Greška prilikom učitavanja vesti.');
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, []);

    if (loading) {
        return (
            <Container className="d-flex justify-content-center mt-5">
                <Spinner animation="border" />
            </Container>
        );
    }

    if (error) {
        return (
            <Container className="mt-4">
                <Alert variant="danger">{error}</Alert>
            </Container>
        );
    }

    return (
        <Container className="mt-4">
            {/* Najnovije vesti */}
            <h2 className="mb-3 border-bottom pb-2">Najnovije vesti</h2>
            <Row xs={1} sm={2} lg={3} className="g-4 mb-5">
                {latestNews.map((news) => (
                    <Col key={news.id}>
                        <NewsCard news={news} />
                    </Col>
                ))}
                {latestNews.length === 0 && (
                    <Col><p className="text-muted">Nema vesti.</p></Col>
                )}
            </Row>

            {/* Najpopularnije */}
            <h2 className="mb-3 border-bottom pb-2">Najpopularnije</h2>
            <Row xs={1} sm={2} lg={3} className="g-4 mb-5">
                {mostRead.map((news) => (
                    <Col key={news.id}>
                        <NewsCard news={news} />
                    </Col>
                ))}
                {mostRead.length === 0 && (
                    <Col><p className="text-muted">Nema vesti.</p></Col>
                )}
            </Row>
        </Container>
    );
};

export default HomePage;